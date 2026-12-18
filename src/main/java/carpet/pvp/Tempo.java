package carpet.pvp;

import carpet.helpers.EntityPlayerActionPack;
import carpet.patches.EntityPlayerMPFake;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The tempo of a long fight, the way strong players keep it: damage is traded in short bursts and nobody stays
 * in range while hurt.
 *
 * <ul>
 *   <li><b>Pre-buff</b>: before the first approach, from a good way off, the bot drinks the buff potions it does not
 *       have (the drinking itself is {@link Restock}'s).</li>
 *   <li><b>Eat at range</b>: when the enemy is out of reach and the bot is below about 70 % health, it eats a
 *       golden apple, and stops at once if the enemy comes in or it is hit.</li>
 *   <li><b>Back off after a trade</b>: with the sword style, after a hit was given or taken at close range the bot
 *       steps back to about seven blocks behind its shield for a short time, then comes in again.</li>
 * </ul>
 *
 * It only runs while the option {@code tempo} is on. While it is busy the style does not fight.
 */
public final class Tempo
{
    private enum Phase { IDLE, EAT, BACKOFF, GUARD }

    /** Health at or under which the bot wants to eat, and the nearest the enemy may be for it to start. */
    private static final float EAT_BELOW = 16.0F;
    private static final double EAT_RANGE = 9.0D;
    /** The enemy coming this close, or the bot being hit, stops a meal. */
    private static final double EAT_ABORT = 5.0D;
    /** A fight is back to normal this many ticks after a meal, and after a failed one. */
    private static final int AFTER_EAT = 70;
    private static final int AFTER_ABORT = 40;

    /** Back-off: how close a trade has to have been, how far the bot goes, how long at most, and the rest after. */
    private static final double TRADE_RANGE = 5.0D;
    private static final double BACK_TO = 7.0D;
    private static final int BACK_MAX = 30;
    private static final int AFTER_BACK = 60;
    /** The enemy at or under this health is pressed, not backed away from. */
    private static final float PRESS_BELOW = 8.0F;

    private final EntityPlayerMPFake bot;
    private Phase phase = Phase.IDLE;
    private int timer;
    private int nextTry;
    private int prevSlot = -1;
    private int swapInv = -1;
    private int swapHot = -1;
    private double lastDealt;
    private boolean traded;
    private int side = 1;
    private int nextGuard;
    /** Ticks of the one sidestep a bot without a shield makes under a diver. */
    private int dodge;

    public Tempo(EntityPlayerMPFake bot)
    {
        this.bot = bot;
    }

    /** True while the tempo has the body. */
    public boolean active()
    {
        return phase != Phase.IDLE;
    }

    /**
     * One tick.
     *
     * @return true while the tempo has the body, so the style must not fight this tick
     */
    public boolean tick(BotPvpConfig cfg, LivingEntity foe, BotBody body, Restock restock)
    {
        if (!cfg.tempo || !bot.isAlive() || foe == null || !foe.isAlive())
        {
            if (phase != Phase.IDLE)
            {
                end(0);
            }
            traded = false;
            return false;
        }
        double dist = bot.distanceTo(foe);

        // Was a hit given or taken since the last tick?
        double dealt = body != null ? body.stats().damageDealt : 0.0D;
        if (dealt > lastDealt + 0.01D || bot.hurtTime >= 9)
        {
            traded = true;
        }
        lastDealt = dealt;

        switch (phase)
        {
            case EAT:
                eat(foe, dist);
                return phase != Phase.IDLE;
            case BACKOFF:
                backoff(foe, dist, body);
                return phase != Phase.IDLE;
            case GUARD:
                guard(foe, dist, body);
                return phase != Phase.IDLE;
            default:
                break;
        }

        if (bot.tickCount >= nextGuard && (divingOnto(foe, dist) || hoveringOver(foe, dist)))
        {
            startGuard();
            return true;
        }

        if (bot.tickCount < nextTry || restock.active())
        {
            return false;
        }
        if (wantsEat(foe, dist) && startEat())
        {
            return true;
        }
        if (restock.prebuff(cfg, dist))
        {
            return true;
        }
        if (traded && cfg.combatStyle == BotPvpConfig.CombatStyle.MELEE && wantsBackoff(foe, dist))
        {
            startBackoff(body);
            return true;
        }
        if (dist > TRADE_RANGE + 2.0D)
        {
            traded = false;
        }
        return false;
    }

    // ---- eating ---------------------------------------------------------------------------------------------------

    private boolean wantsEat(LivingEntity foe, double dist)
    {
        return bot.getHealth() <= EAT_BELOW && bot.getHealth() >= 3.0F && dist >= EAT_RANGE
                && foe.getY() - bot.getY() < 6.0D && !foe.isFallFlying()
                && bot.onGround() && !bot.isFallFlying() && !bot.isInWater();
    }

    private int appleSlot()
    {
        Inventory inv = bot.getInventory();
        int enchanted = -1;
        for (int i = 0; i < 36; i++)
        {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.GOLDEN_APPLE))
            {
                return i;
            }
            if (enchanted < 0 && stack.is(Items.ENCHANTED_GOLDEN_APPLE))
            {
                enchanted = i;
            }
        }
        return enchanted;
    }

    private boolean startEat()
    {
        int slot = appleSlot();
        if (slot < 0)
        {
            nextTry = bot.tickCount + 100;
            return false;
        }
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.stopNavigation();
        pack.stopMovement();
        prevSlot = bot.getInventory().getSelectedSlot();
        if (slot >= 9)
        {
            swapInv = slot;
            swapHot = prevSlot;
            bot.inventoryMenu.clicked(slot, swapHot, ContainerInput.SWAP, bot);
        }
        else
        {
            pack.setSlot(slot + 1);
        }
        phase = Phase.EAT;
        timer = 0;
        return true;
    }

    private void eat(LivingEntity foe, double dist)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.stopMovement();
        if (dist < EAT_ABORT || bot.hurtTime > 0)
        {
            end(AFTER_ABORT);
            return;
        }
        if (timer == 3)
        {
            pack.start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.continuous());
        }
        else if (timer > 45 || (timer > 8 && !bot.isUsingItem()))
        {
            end(AFTER_EAT);
            return;
        }
        timer++;
    }

    // ---- backing off ----------------------------------------------------------------------------------------------

    private boolean wantsBackoff(LivingEntity foe, double dist)
    {
        return dist <= TRADE_RANGE && foe.onGround() && !foe.isFallFlying()
                && foe.getHealth() > PRESS_BELOW && bot.getHealth() >= 4.0F
                && bot.onGround() && !bot.isFallFlying() && !bot.isInWater();
    }

    private void startBackoff(BotBody body)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.stopNavigation();
        pack.stopMovement();
        phase = Phase.BACKOFF;
        timer = 0;
        side = bot.getRandom().nextBoolean() ? 1 : -1;
        traded = false;
    }

    private void backoff(LivingEntity foe, double dist, BotBody body)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        if (dist >= BACK_TO || timer >= BACK_MAX || bot.getHealth() < 4.0F || foe.isFallFlying()
                || foe.getY() - bot.getY() > 3.0D)
        {
            end(AFTER_BACK);
            return;
        }
        Gaze.turnToward(bot, foe.getEyePosition(), 30.0F);
        pack.setSprinting(false);
        pack.setForward(-1.0F);
        if (timer % 12 == 0)
        {
            side = -side;
        }
        pack.setStrafing(0.6F * side);
        if (body != null && body.hasShield())
        {
            body.raiseShield();
        }
        timer++;
    }

    // ---- guarding against a dive --------------------------------------------------------------------------------

    /** The enemy is well above, close enough to arrive soon, and falling or gliding down at the bot. */
    private boolean divingOnto(LivingEntity foe, double dist)
    {
        double above = foe.getY() - bot.getY();
        if (above < 4.0D || dist > 40.0D || foe.onGround() || bot.isFallFlying())
        {
            return false;
        }
        return foe.getDeltaMovement().y < -0.25D || foe.fallDistance > 2.5F;
    }

    /** The enemy is above and within ten blocks, in the air: a dive can start any tick, so the shield goes up first. */
    private boolean hoveringOver(LivingEntity foe, double dist)
    {
        double above = foe.getY() - bot.getY();
        return above >= 4.0D && dist <= 10.0D && !foe.onGround() && !bot.isFallFlying();
    }

    private void startGuard()
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.stopNavigation();
        pack.stopMovement();
        phase = Phase.GUARD;
        timer = 0;
        dodge = 0;
        side = bot.getRandom().nextBoolean() ? 1 : -1;
    }

    /**
     * A shield stops a mace smash completely, so against a dive the bot stands behind it, facing the diver. Without a
     * shield it sidesteps at the last moment, because a dive cannot turn.
     */
    private void guard(LivingEntity foe, double dist, BotBody body)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        boolean landed = foe.onGround() || foe.getY() - bot.getY() < 1.5D;
        if (timer > 100 || !foe.isAlive() || (landed && dist > 6.0D) || (landed && timer > 12 && bot.hurtTime == 0 && dist < 4.0D))
        {
            end(25);
            nextGuard = bot.tickCount + 30;
            return;
        }
        Gaze.turnToward(bot, foe.getEyePosition(), 30.0F);
        if (body != null && body.hasShield())
        {
            // The shield is held in the main hand, the totem stays in the offhand.
            pack.setSprinting(false);
            pack.setForward(0.0F);
            pack.setStrafing(0.0F);
            body.raiseShield();
        }
        else if (dist < 9.0D && foe.getY() - bot.getY() < 9.0D)
        {
            // No shield: one sidestep, late, in one direction, the way a person leaves the spot under a diver.
            if (dodge++ < 14)
            {
                pack.setSprinting(true);
                pack.setForward(0.0F);
                pack.setStrafing(1.0F * side);
            }
            else
            {
                pack.setSprinting(false);
                pack.setStrafing(0.0F);
            }
        }
        else
        {
            pack.setSprinting(false);
            pack.setForward(0.0F);
            pack.setStrafing(0.0F);
        }
        timer++;
    }

    // ---- ending ---------------------------------------------------------------------------------------------------

    private void end(int wait)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        if (phase == Phase.EAT)
        {
            pack.start(EntityPlayerActionPack.ActionType.USE, null);
            bot.releaseUsingItem();
            if (swapInv >= 9 && swapHot >= 0)
            {
                bot.inventoryMenu.clicked(swapInv, swapHot, ContainerInput.SWAP, bot);
            }
            if (prevSlot >= 0)
            {
                pack.setSlot(prevSlot + 1);
            }
        }
        pack.stopMovement();
        pack.stopNavigation();
        swapInv = -1;
        swapHot = -1;
        prevSlot = -1;
        phase = Phase.IDLE;
        timer = 0;
        nextTry = bot.tickCount + wait;
    }

    /** Whether the bot is backing away, for the brain to put the shield down once it is over. */
    public boolean backingOff()
    {
        return phase == Phase.BACKOFF;
    }
}
