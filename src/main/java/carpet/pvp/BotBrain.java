package carpet.pvp;

import carpet.helpers.EntityPlayerActionPack;
import carpet.patches.EntityPlayerMPFake;
import carpet.pvp.style.BotStyle;
import carpet.pvp.style.StyleIndex;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;
import java.util.UUID;

/**
 * Per-bot PvP combat-AI driver. One instance per {@link EntityPlayerMPFake}, ticked once per
 * game tick from {@link EntityPlayerActionPack#onUpdate()}.
 *
 * <p>The brain does not reimplement combat or navigation — it <em>drives</em> the existing
 * action-pack primitives ({@code setNavChase}, {@code setStrafing}, {@code stopNavigation},
 * ...) and survival helpers in {@link CombatUtils}. It runs a fixed priority pipeline each
 * tick: survival reflexes → retreat check → target acquisition → engage, and the engage step
 * belongs to the bot's combat {@link BotStyle}. The body and the style are built once and kept for
 * as long as the settings that shape them; the style is swapped when the combat style changes.</p>
 */
public final class BotBrain
{
    /** Number of ticks a revenge target stays "hot" after the last hit taken. */
    private static final long REVENGE_MEMORY_TICKS = 100L;
    /** How many target ranges away the fighter a bot is already fighting may get before the bot lets it go. */
    private static final double KEEP_RANGES = 2.0D;

    private final EntityPlayerMPFake bot;
    private final Perception perception = new Perception();
    private final Restock restock;
    private final Tempo tempo;
    private boolean restocking;
    private boolean tempoBusy;

    private BotBody body;
    private BotStyle style;
    private BotPvpConfig.CombatStyle styleKind;
    private BotPvpConfig.Difficulty difficulty;
    private UUID perceivedTarget;
    /** Game tick the fight being watched started, and the damage the counters stood at when it did. */
    private long matchStart;
    private double matchDealt;
    private double matchTaken;
    /** The death of the current target this brain has already recorded, so a fight is recorded once. */
    private long recordedDeath = Long.MIN_VALUE;
    private UUID brainChaseTarget;
    private boolean warnedFallback;

    public BotBrain(EntityPlayerMPFake bot)
    {
        this.bot = bot;
        this.restock = new Restock(bot);
        this.tempo = new Tempo(bot);
    }

    /** What the bot does with a shulker box in a long fight. */
    public Restock restock()
    {
        return restock;
    }

    /** The body of this bot, or null while combat has never been on. */
    public BotBody body()
    {
        return body;
    }

    /** The style that is driving the engage step, or null while there is none. */
    public BotStyle style()
    {
        return style;
    }

    /** What the bot knows of itself and its target. */
    public Perception perception()
    {
        return perception;
    }

    /**
     * The entity the bot is fighting right now, or null while it is not fighting one.
     */
    public LivingEntity target()
    {
        if (perceivedTarget == null)
        {
            return null;
        }
        return bot.level().getEntity(perceivedTarget) instanceof LivingEntity living ? living : null;
    }

    /** True when the bot has a body and a style, which fighting needs. */
    public boolean ready()
    {
        return body != null && style != null;
    }

    public void tick()
    {
        BotPvpConfig cfg = bot.getPvpConfig();
        if (cfg == null) return;

        EntityPlayerActionPack pack = bot.getActionPack();
        if (pack == null) return;

        // 1) Survival reflexes run regardless of the combat toggle.
        applySurvival(cfg, pack);

        // 2) Combat disabled -> make sure nothing is left running.
        if (!cfg.combat)
        {
            disengage(pack);
            return;
        }
        if (!ready())
        {
            body = new BotBody(bot, pack, BotBody.profileFor(cfg.skill, BotPvpConfig.SENSITIVITY),
                    new Random(bot.getRandom().nextLong()), cfg.clicksPerSecond);
        }
        styleKind = switchStyle(cfg);

        // 2b) Restock: a shulker box is gone through when the enemy is far enough off for a player to bother.
        LivingEntity foe = seeing(resolveTarget(cfg), pack);
        if (restock.tick(cfg, foe))
        {
            if (!restocking)
            {
                restocking = true;
                disengage(pack);
            }
            return;
        }
        restocking = false;

        // 2c) Tempo: pre-buff, eat at range, back off after a trade. The style is paused, not dropped, while it runs.
        if (tempo.tick(cfg, foe, body, restock))
        {
            if (!tempoBusy)
            {
                tempoBusy = true;
                pause(pack);
            }
            return;
        }
        if (tempoBusy)
        {
            tempoBusy = false;
            if (body != null && body.shieldRaised())
            {
                body.lowerShield();
            }
        }

        // 3) Retreat: below the configured HP threshold, break off the engagement.
        if (bot.getHealth() <= cfg.retreatHealth)
        {
            disengage(pack);
            return;
        }

        // 4) Acquire a target (revenge first, then auto-target scan).
        LivingEntity target = foe;
        if (target == null)
        {
            disengage(pack);
            return;
        }
        if (!target.getUUID().equals(perceivedTarget))
        {
            perception.reset();
            perceivedTarget = target.getUUID();
            startMatch();
        }
        perception.update(bot, target);
        watchMatch(target);

        // 5) Engage: what the bot perceives in, what the planner decides, what the body does.
        style.engage(body, perception, cfg, target, pack);
    }

    /**
     * Records the fight once it is over. A bot records it when it beat the target it was fighting: the loser is
     * the one that is dead and cannot, so between them exactly one of the two records anything, and
     * {@link MatchHistory} gets a result with both sides' damage in it for the web panel to show.
     */
    private void watchMatch(LivingEntity target)
    {
        if (body == null)
        {
            return;
        }
        // A fake player is put back a tick after it dies, before anyone else's brain runs again, so the death
        // is read off the tick it happened on rather than off a flag that is already gone by then.
        long died = target instanceof EntityPlayerMPFake dead ? dead.diedTick() : Long.MIN_VALUE;
        if (died == Long.MIN_VALUE || died == recordedDeath)
        {
            return;
        }
        recordedDeath = died;
        BotStats stats = body.stats();
        long ticks = bot.level().getGameTime() - matchStart;
        MatchHistory.record(new MatchHistory.Match(bot.getName().getString(), nameOf(target),
                bot.getName().getString(), ticks, stats.damageDealt - matchDealt,
                stats.damageTaken - matchTaken));
        matchDealt = stats.damageDealt;
        matchTaken = stats.damageTaken;
        matchStart = bot.level().getGameTime();
    }

    private static String nameOf(LivingEntity target)
    {
        return target instanceof EntityPlayerMPFake fake ? fake.getName().getString()
                : target.getName().getString();
    }

    /** One style per combat style; the ones without an implementation fall back to the sword. */
    private BotPvpConfig.CombatStyle switchStyle(BotPvpConfig cfg)
    {
        if (style != null && styleKind == cfg.combatStyle)
        {
            style.reconfigure(cfg);
            return styleKind;
        }
        styleKind = cfg.combatStyle;
        difficulty = cfg.difficulty;
        if (!StyleIndex.has(cfg.combatStyle) && !warnedFallback)
        {
            warnedFallback = true;
            bot.level().getServer().getPlayerList().broadcastSystemMessage(Component.literal(
                    "Bot " + bot.getName().getString() + ": combat style " + cfg.combatStyle
                            + " has no implementation yet, fighting with the sword"), false);
        }
        style = StyleIndex.create(cfg.combatStyle, bot, body, cfg, new Random(bot.getRandom().nextLong()));
        return styleKind;
    }

    private int lastOffhandSwap = -100;

    /** True while holding the shield is safe: a grounded opponent close by, a bot with plenty of health, no totem race. */
    private boolean wantsShieldNow()
    {
        LivingEntity foe = target();
        if (foe == null || bot.getHealth() < 14.0F)
        {
            return false;
        }
        if (!foe.onGround() || foe.isFallFlying() || foe.fallDistance > 0.5F)
        {
            return false;
        }
        double dy = foe.getY() - bot.getY();
        return dy < 2.5 && bot.distanceTo(foe) <= 8.0;
    }

    // ---- vision: a bot sees what is in front of it, and has to look for the rest ---------------------------------

    /** Ticks a target that left the field of view is still followed from memory. */
    private static final int MEMORY_TICKS = 25;
    /** Degrees the head turns per tick while it searches, about what a quick flick of a mouse gives. */
    private static final float SEARCH_STEP = 22.0F;
    private int lostTicks;
    private net.minecraft.world.phys.Vec3 lastKnown;
    private int scanSide = 1;

    /**
     * The target as far as the bot can see it. Something in front of the bot, something that hit it a moment ago and
     * something touching it is seen; something behind it is not, and the bot has to turn to find it. A bot in the air
     * keeps its target, because a flier looks around freely.
     */
    private LivingEntity seeing(LivingEntity foe, EntityPlayerActionPack pack)
    {
        if (foe == null || !foe.isAlive())
        {
            lostTicks = 0;
            lastKnown = null;
            return foe;
        }
        boolean aware = !bot.onGround() || bot.isFallFlying() || foe.isFallFlying() || bot.hurtTime > 0
                || bot.tickCount - bot.getLastHurtByMobTimestamp() < 30 || bot.distanceTo(foe) < 2.2D
                || Gaze.inView(bot, foe.getEyePosition());
        if (aware)
        {
            lostTicks = 0;
            lastKnown = foe.getEyePosition();
            return foe;
        }
        lostTicks++;
        if (lostTicks <= MEMORY_TICKS)
        {
            return foe;
        }
        // Out of sight and out of memory: stop, turn toward where it was last seen, then sweep around.
        pack.stopMovement();
        pack.setSprinting(false);
        if (lastKnown != null && !Gaze.inView(bot, lastKnown))
        {
            Gaze.turnToward(bot, lastKnown, SEARCH_STEP);
        }
        else
        {
            if (lostTicks % 40 == 0)
            {
                scanSide = -scanSide;
            }
            pack.look(bot.getYRot() + 14.0F * scanSide, bot.getXRot());
        }
        return null;
    }

    private void applySurvival(BotPvpConfig cfg, EntityPlayerActionPack pack)
    {
        // The action pack's own auto-eat belongs to the navigation, so the per-bot switch is passed to it as
        // the navigation option of the same name: a bot with autoFood off never eats on its way somewhere.
        pack.setNavOption("autoEat", cfg.autoFood);
        if (cfg.autoTotem)
        {
            // The totem always lives in the offhand. A shield is held in the main hand, from the hotbar, when the
            // body needs to block (see BotBody.raiseShield), so there is nothing to swap in and out of the offhand.
            if (!CombatUtils.offhandHolds(bot, net.minecraft.world.item.Items.TOTEM_OF_UNDYING)
                    && bot.tickCount - lastOffhandSwap >= 10
                    && CombatUtils.ensureTotemInOffhand(bot))
            {
                lastOffhandSwap = bot.tickCount;
            }
        }
    }

    /** Opens the fight the match result is measured over, from where this bot's damage counters stand. */
    private void startMatch()
    {
        matchStart = bot.level().getGameTime();
        if (body != null)
        {
            matchDealt = body.stats().damageDealt;
            matchTaken = body.stats().damageTaken;
        }
    }

    /** Stops what the style has running without forgetting the fight, for the tempo to take the body for a while. */
    private void pause(EntityPlayerActionPack pack)
    {
        if (brainChaseTarget != null && brainChaseTarget.equals(pack.getNavChaseTarget()))
        {
            pack.stopNavigation();
            brainChaseTarget = null;
        }
        if (style != null)
        {
            style.disengage(body);
            body.reset();
        }
    }

    private void disengage(EntityPlayerActionPack pack)
    {
        // Only stop a chase this brain started, so /player ... nav chase keeps working with combat off.
        if (brainChaseTarget != null && brainChaseTarget.equals(pack.getNavChaseTarget()))
        {
            pack.stopNavigation();
            brainChaseTarget = null;
        }
        if (style != null)
        {
            style.disengage(body);
            body.reset();
        }
        perceivedTarget = null;
        perception.reset();
        startMatch();
    }

    private LivingEntity resolveTarget(BotPvpConfig cfg)
    {
        // Revenge: retaliate against a recent attacker if still valid.
        if (cfg.revenge && bot.lastAttackerUUID != null)
        {
            long age = bot.level().getGameTime() - bot.lastAttackerTick;
            if (age >= 0 && age < REVENGE_MEMORY_TICKS && bot.level() instanceof ServerLevel sl)
            {
                Entity a = sl.getEntity(bot.lastAttackerUUID);
                if (a instanceof LivingEntity le && le.isAlive()
                        && TargetSelector.isValidTarget(bot, cfg, le)
                        && bot.distanceToSqr(le) <= cfg.targetRange * cfg.targetRange)
                {
                    return le;
                }
            }
        }

        if (!cfg.autoTarget)
        {
            return null;
        }
        LivingEntity selected = TargetSelector.select(bot, cfg);
        return selected != null ? selected : held(cfg);
    }

    /**
     * The fighter the bot is already fighting, kept while nobody is inside its target range. A fight does not end
     * because one side was thrown out of the range it would start one in: a mace's Wind Burst puts its wielder
     * more than twenty blocks over the target it has just hit, and it comes down on the same target.
     */
    private LivingEntity held(BotPvpConfig cfg)
    {
        LivingEntity current = target();
        if (current == null || !current.isAlive() || !TargetSelector.isValidTarget(bot, cfg, current))
        {
            return null;
        }
        double keep = cfg.targetRange * KEEP_RANGES;
        return bot.distanceToSqr(current) <= keep * keep ? current : null;
    }

    /** The difficulty the current style was built for. */
    public BotPvpConfig.Difficulty difficulty()
    {
        return difficulty;
    }
}