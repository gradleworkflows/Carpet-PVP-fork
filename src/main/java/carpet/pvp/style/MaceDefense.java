package carpet.pvp.style;

import carpet.patches.EntityPlayerMPFake;
import carpet.pvp.BotBody;
import carpet.pvp.BotPvpConfig;
import carpet.pvp.Perception;
import carpet.pvp.mace.MaceActions;
import carpet.pvp.mace.MaceGear;
import carpet.pvp.sim.DuelSim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

import java.util.Random;

/**
 * What a sword fighter does when a mace comes down on it, the way people actually play it: nobody swings a
 * sword at a diver and hits every time. Most put the shield up, some wait for the diver with a spear, some
 * throw a wind charge to push the diver off line, and some simply step aside or get it wrong.
 *
 * <p>One answer is picked when the dive is seen, with a short reaction delay, and kept until the diver
 * lands or goes away. While it runs the sword does not swing: the style hands the whole tick to this class.
 * The spear and the wind charge are only tried when the bot carries them, and each one is thrown away now
 * and then so that the answer is not perfect. It is controlled by the style option {@code sword.macedefense}.</p>
 */
public final class MaceDefense
{
    private enum Answer { SHIELD, WIND, SPEAR, STEP }

    /** Chances out of a hundred, before the ones the bot cannot do are given to the shield. */
    private static final int SHIELD = 55;
    private static final int WIND = 20;
    private static final int SPEAR = 15;
    /** The nearest height above the bot, in blocks, that counts as a dive. */
    private static final double MIN_HEIGHT = 0.8D;
    /** The furthest sideways distance, in blocks, at which a dive is answered. */
    private static final double MAX_FLAT = 7.0D;
    /** Chance out of a hundred that a wind charge is really thrown, and a spear jab really made. */
    private static final int THROW_CHANCE = 75;
    private static final int JAB_CHANCE = 70;

    private final EntityPlayerMPFake bot;
    private final MaceGear gear;
    private final Random random;
    private MaceActions actions;

    private boolean active;
    private Answer answer;
    private int step;
    private int delay;
    private int restoreSlot;
    private int side = 1;

    public MaceDefense(EntityPlayerMPFake bot, MaceGear gear, Random random)
    {
        this.bot = bot;
        this.gear = gear;
        this.random = random;
    }

    /**
     * One tick. Returns true when the dive was answered and the body has been ticked, so the style must not
     * act this tick; false when there is no dive and the style fights as usual.
     */
    public boolean tick(BotBody body, Perception.Snapshot now, LivingEntity target, BotPvpConfig cfg)
    {
        if (!cfg.flag("sword.macedefense") || !diving(target))
        {
            finish(body);
            return false;
        }
        if (!active)
        {
            start(body);
        }
        if (actions == null)
        {
            actions = new MaceActions(body);
        }
        int still = DuelSim.action(0, 0, false, false, false);
        boolean block = false;
        int action = still;
        switch (answer)
        {
            case SHIELD -> block = body.hasShield();
            case STEP -> action = DuelSim.action(0, side, false, false, false);
            case WIND ->
            {
                if (delay > 0)
                {
                    delay--;
                }
                else if (step == 0)
                {
                    body.requestSlot(gear.chargeSlot());
                    step = 1;
                }
                else if (step == 1 && body.currentSlot() == gear.chargeSlot())
                {
                    if (random.nextInt(100) < THROW_CHANCE)
                    {
                        actions.useMainHand();
                    }
                    body.requestSlot(restoreSlot);
                    step = 2;
                }
                block = step == 2 && body.hasShield();
            }
            case SPEAR ->
            {
                if (delay > 0)
                {
                    delay--;
                }
                else if (step == 0)
                {
                    body.requestSlot(gear.spearSlot());
                    step = 1;
                }
                else if (step == 1 && body.currentSlot() == gear.spearSlot() && close(target))
                {
                    if (random.nextInt(100) < JAB_CHANCE)
                    {
                        actions.jab();
                    }
                    body.requestSlot(restoreSlot);
                    step = 2;
                }
                block = step == 2 && body.hasShield();
            }
        }
        body.tick(now, target, action, block);
        return true;
    }

    /** Puts the hotbar back and forgets the answer once the dive is over. */
    public void finish(BotBody body)
    {
        if (!active)
        {
            return;
        }
        active = false;
        answer = null;
        if (body.currentSlot() != restoreSlot && body.pendingSlot() != restoreSlot)
        {
            body.requestSlot(restoreSlot);
        }
    }

    private void start(BotBody body)
    {
        gear.refresh();
        active = true;
        step = 0;
        restoreSlot = body.currentSlot();
        side = random.nextBoolean() ? 1 : -1;
        // Everyone needs a moment to see it coming, and the ones that take more steps need a little more.
        delay = 2 + random.nextInt(5);
        int shield = body.hasShield() ? SHIELD : 0;
        int wind = gear.chargeSlot() >= 0 ? WIND : 0;
        int spear = gear.spearSlot() >= 0 ? SPEAR : 0;
        int aside = 100 - SHIELD - WIND - SPEAR;
        // The answers the bot cannot give are given to the shield, or to stepping aside when it has no shield.
        int spare = (SHIELD - shield) + (WIND - wind) + (SPEAR - spear);
        if (shield > 0)
        {
            shield += spare;
        }
        else
        {
            aside += spare;
        }
        int roll = random.nextInt(shield + wind + spear + aside);
        if (roll < shield)
        {
            answer = Answer.SHIELD;
        }
        else if (roll < shield + wind)
        {
            answer = Answer.WIND;
        }
        else if (roll < shield + wind + spear)
        {
            answer = Answer.SPEAR;
        }
        else
        {
            answer = Answer.STEP;
        }
    }

    /** A target with a mace in its hand that is above the bot, on its way down or gliding, and near. */
    private boolean diving(LivingEntity target)
    {
        if (target == null || target.onGround() || !target.getMainHandItem().is(Items.MACE))
        {
            return false;
        }
        double height = target.getY() - bot.getY();
        double flat = Math.hypot(target.getX() - bot.getX(), target.getZ() - bot.getZ());
        if (height < MIN_HEIGHT || flat > MAX_FLAT)
        {
            return false;
        }
        return target.getDeltaMovement().y < 0.05D || target.isFallFlying();
    }

    /** True when the diver is within the reach of a spear jab. */
    private boolean close(LivingEntity target)
    {
        double height = target.getY() - bot.getY();
        double flat = Math.hypot(target.getX() - bot.getX(), target.getZ() - bot.getZ());
        return flat <= 4.2D && height >= 0.2D && height <= 5.0D;
    }
}
