package carpet.pvp.ranged;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ChargedProjectiles;

/**
 * Chooses which tipped arrow a crossbow is loaded with.
 *
 * <p>A crossbow takes the first arrow stack it finds in the inventory, so the choice is made by putting the wanted
 * stack in front of the others before the crossbow is loaded. Slow falling comes first, because a mace hits for the
 * height it fell and an arrow that takes the fall away takes the mace's damage with it; weakness and slowness follow,
 * each only while the target has not got it yet; then the firework rocket, which hits hardest, and harming as the
 * finisher, which goes first once the target is low.</p>
 */
public final class ArrowPick
{
    private enum Kind { SLOW_FALLING, WEAKNESS, SLOWNESS, HARMING, FIREWORK }

    /** The health at which the target is finished with harming rather than debuffed. */
    private static final float FINISH_BELOW = 8.0F;

    private ArrowPick()
    {
    }

    /** Moves the arrow stack the target needs most to the front of the arrow stacks, when the bot carries one. */
    public static boolean pick(EntityPlayerMPFake bot, LivingEntity foe)
    {
        if (foe == null)
        {
            return false;
        }
        Inventory inventory = bot.getInventory();
        int first = -1;
        int[] slot = {-1, -1, -1, -1, -1};
        for (int i = 0; i < inventory.getContainerSize(); i++)
        {
            ItemStack stack = inventory.getItem(i);
            if (!isArrow(stack))
            {
                continue;
            }
            if (first < 0)
            {
                first = i;
            }
            Kind kind = kindOf(stack);
            if (kind != null && slot[kind.ordinal()] < 0)
            {
                slot[kind.ordinal()] = i;
            }
        }
        if (first < 0)
        {
            return false;
        }
        Kind want = want(foe, slot);
        int at = want == null ? -1 : slot[want.ordinal()];
        if (at >= 0 && at != first)
        {
            ItemStack front = inventory.getItem(first);
            inventory.setItem(first, inventory.getItem(at));
            inventory.setItem(at, front);
        }
        return inventory.getItem(first).is(Items.FIREWORK_ROCKET);
    }

    /** True when the crossbow in hand is loaded with a firework rocket, whose flight is not an arrow's. */
    public static boolean loaded(ItemStack crossbow)
    {
        ChargedProjectiles charged = crossbow.get(DataComponents.CHARGED_PROJECTILES);
        return charged != null && charged.contains(Items.FIREWORK_ROCKET);
    }

    private static Kind want(LivingEntity foe, int[] slot)
    {
        float health = foe.getHealth() + foe.getAbsorptionAmount();
        Kind[] order = health <= FINISH_BELOW
                ? new Kind[] {Kind.HARMING, Kind.FIREWORK, Kind.SLOW_FALLING, Kind.WEAKNESS, Kind.SLOWNESS}
                : new Kind[] {Kind.SLOW_FALLING, Kind.WEAKNESS, Kind.SLOWNESS, Kind.FIREWORK, Kind.HARMING};
        for (Kind kind : order)
        {
            if (slot[kind.ordinal()] < 0)
            {
                continue;
            }
            if (kind == Kind.HARMING || kind == Kind.FIREWORK || !foe.hasEffect(effectOf(kind)))
            {
                return kind;
            }
        }
        return slot[Kind.HARMING.ordinal()] >= 0 ? Kind.HARMING : null;
    }

    private static Holder<MobEffect> effectOf(Kind kind)
    {
        switch (kind)
        {
            case SLOW_FALLING:
                return MobEffects.SLOW_FALLING;
            case WEAKNESS:
                return MobEffects.WEAKNESS;
            default:
                return MobEffects.SLOWNESS;
        }
    }

    private static boolean isArrow(ItemStack stack)
    {
        return stack.is(Items.ARROW) || stack.is(Items.TIPPED_ARROW) || stack.is(Items.SPECTRAL_ARROW)
                || stack.is(Items.FIREWORK_ROCKET);
    }

    private static Kind kindOf(ItemStack stack)
    {
        if (stack.is(Items.FIREWORK_ROCKET))
        {
            return Kind.FIREWORK;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null)
        {
            return null;
        }
        for (MobEffectInstance effect : contents.getAllEffects())
        {
            Holder<MobEffect> held = effect.getEffect();
            if (held.equals(MobEffects.SLOW_FALLING))
            {
                return Kind.SLOW_FALLING;
            }
            if (held.equals(MobEffects.WEAKNESS))
            {
                return Kind.WEAKNESS;
            }
            if (held.equals(MobEffects.SLOWNESS))
            {
                return Kind.SLOWNESS;
            }
            if (held.equals(MobEffects.INSTANT_DAMAGE))
            {
                return Kind.HARMING;
            }
        }
        return null;
    }
}
