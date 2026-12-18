package carpet.pvp;

import carpet.helpers.EntityPlayerActionPack;
import carpet.patches.EntityPlayerMPFake;
import carpet.pvp.nav.BotNavMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What a player does with a shulker box in the middle of a long fight: get away from the enemy, put the box on
 * the ground, open it, take what the fight has used up, close it, break it and pick it up again.
 *
 * <p>The bot only starts this when the enemy is a good way off, because that is the only time a player would, and
 * it gives the whole thing up the moment the enemy is close or the bot is hurt. If the box is already out when
 * that happens and there is still a little room, the bot tries to grab it back first, which is what a player
 * does rather than leave a box full of totems on the floor. Everything that touches the world is what a player's
 * own hands would do: place with the box in the hand, open by using the block, move stacks with menu clicks,
 * craft in the two-by-two grid, break and walk over the drop.</p>
 */
public final class Restock
{
    private enum Phase { IDLE, DRINK, MEND, RETURN, PLACE, OPEN, TAKE, CLOSE, CRAFT, BREAK, PICKUP }

    /** Item kinds the bot knows how to use, in the order of the arrays below. */
    private static final int TOTEM = 0;
    private static final int GAPPLE = 1;
    private static final int POTION = 2;
    private static final int WIND = 3;
    private static final int PEARL = 4;
    private static final int ROCKET = 5;
    private static final int XP = 6;
    private static final int ROD = 7;
    private static final int ARMOR = 8;
    private static final int KINDS = 9;

    /** At or below this many of a kind, a box that has more of it is worth stopping for. */
    private static final int[] LOW = {1, 2, 1, 2, 1, 3, 4, 0, 0};
    /** The bot stops taking a kind once it holds this many. */
    private static final int[] CAP = {4, 24, 12, 64, 16, 64, 32, 16, 4};

    /** Blocks the enemy has to be away for the bot to start. */
    private static final double SAFE_RANGE = 10.0D;
    /** Blocks inside which the enemy ends the restock. */
    private static final double THREAT_RANGE = 6.0D;
    /** Blocks inside which the bot no longer tries to grab the box back. */
    private static final double GRAB_RANGE = 3.0D;
    /** Ticks the bot takes to break the box when it has the time, and when it is grabbing it. */
    private static final int BREAK_TICKS = 12;
    private static final int GRAB_TICKS = 6;
    /** Ticks before the next attempt, after a restock and after one that did not happen. */
    private static final int AFTER_DONE = 120;
    private static final int AFTER_FAIL = 100;
    private static final int AFTER_NOTHING = 60;

    private final EntityPlayerMPFake bot;

    private Phase phase = Phase.IDLE;
    private int timer;
    private int nextTry;
    private BlockPos spot;
    private BlockPos box;
    private int takeIndex;
    private final boolean[] need = new boolean[KINDS];
    private int craftStep;
    private int rodSlot;
    private int rodsToPlace;
    private boolean grabbing;
    /** The hotbar slot held before the restock or upkeep, which goes back in hand when it ends. */
    private int prevSlot = -1;
    /** True when the enemy is low or busy and the bot is allowed to go through its box closer to him. */
    private boolean lull;
    private int nextUpkeep;
    private int drinkSlot = -1;
    private int mendThrown;
    private int mendLimit;
    /** A box the bot had to leave out when the enemy came; it goes back for it once the coast is clear. */
    private BlockPos lostBox;
    private int lostSince;

    /** Boxes the bot has been through from start to finish. */
    public int restocks;
    /** Why the last restock ended, for the log. */
    public String note = "";

    public Restock(EntityPlayerMPFake bot)
    {
        this.bot = bot;
    }

    /** True while a restock is going on. */
    public boolean active()
    {
        return phase != Phase.IDLE;
    }

    /**
     * One tick of the restock.
     *
     * @param foe the fighter the bot would be fighting, or null when there is none in range
     * @return true while the restock has the body, so the style must not fight this tick
     */
    public boolean tick(BotPvpConfig cfg, LivingEntity foe)
    {
        if (!cfg.restock || !bot.isAlive())
        {
            if (phase != Phase.IDLE)
            {
                abandon("switched off", false);
            }
            return false;
        }
        double dist = foe == null ? Double.MAX_VALUE : bot.distanceTo(foe);
        if (foe != null)
        {
            // A gliding or diving foe covers ten blocks in half a second, so judge by where it will be, not where it is.
            double speed = foe.getDeltaMovement().length();
            if (speed > 0.35D || foe.isFallFlying())
            {
                dist = Math.max(0.0D, dist - Math.min(45.0D, Math.max(speed, foe.isFallFlying() ? 0.8D : 0.0D) * 24.0D));
            }
        }
        if (phase == Phase.IDLE)
        {
            return begin(dist, foe);
        }

        if (phase == Phase.RETURN)
        {
            returnForBox(dist);
            return phase != Phase.IDLE;
        }

        double threatRange = lull ? 4.0D : THREAT_RANGE;
        float lowHealth = lull ? 4.0F : 8.0F;
        if (phase == Phase.DRINK || phase == Phase.MEND)
        {
            if (dist < threatRange || bot.hurtTime > 0 || bot.getHealth() < lowHealth)
            {
                stopUsing();
                note = "interrupted";
                reset(40);
                return false;
            }
            if (phase == Phase.DRINK)
            {
                drink(bot.getActionPack());
            }
            else
            {
                mend(bot.getActionPack());
            }
            return phase != Phase.IDLE;
        }

        boolean threatened = dist < threatRange || bot.hurtTime > 0 || bot.getHealth() < lowHealth;
        if (threatened && phase != Phase.BREAK && phase != Phase.PICKUP)
        {
            if (!interrupt(dist))
            {
                return false;
            }
        }
        else if (threatened && dist < GRAB_RANGE)
        {
            abandon("enemy on top of the box", true);
            return false;
        }

        EntityPlayerActionPack pack = bot.getActionPack();
        switch (phase)
        {
            case PLACE -> place(pack);
            case OPEN -> open(pack);
            case TAKE -> take();
            case CLOSE -> close();
            case CRAFT -> craft();
            case BREAK -> breakBox(pack);
            case PICKUP -> pickup(pack);
            default -> { }
        }
        return phase != Phase.IDLE;
    }

    // ---- starting ----------------------------------------------------------------------------------------------

    private boolean begin(double dist, LivingEntity foe)
    {
        if (bot.tickCount < nextTry)
        {
            return false;
        }
        boolean foeLow = foe != null && foe.getHealth() <= 8.0F;
        boolean foeBusy = foe != null && foe.isUsingItem();
        boolean foeDry = foe instanceof net.minecraft.world.entity.player.Player p && totemsOf(p) <= 1;
        lull = dist >= 6.0D && dist < SAFE_RANGE && (foeLow || foeBusy || foeDry);
        if ((dist < SAFE_RANGE && !lull) || !bot.onGround() || bot.isFallFlying() || bot.isInWater()
                || bot.getHealth() < (lull ? 4.0F : 10.0F))
        {
            lull = false;
            return false;
        }
        prevSlot = bot.getInventory().getSelectedSlot();
        swapArmor();
        if (bot.tickCount >= nextUpkeep)
        {
            if (startDrink())
            {
                return true;
            }
            if (startMend())
            {
                return true;
            }
            nextUpkeep = bot.tickCount + 60;
        }
        if (lostBox != null)
        {
            if (bot.tickCount - lostSince > 2400
                    || !(bot.level().getBlockState(lostBox).getBlock() instanceof ShulkerBoxBlock))
            {
                lostBox = null;
            }
            else
            {
                box = lostBox;
                phase = Phase.RETURN;
                timer = 0;
                return true;
            }
        }
        int slot = shulkerSlot();
        if (slot < 0)
        {
            nextTry = bot.tickCount + AFTER_NOTHING;
            return false;
        }
        BlockPos where = findSpot(foe);
        if (where == null)
        {
            nextTry = bot.tickCount + AFTER_NOTHING;
            return false;
        }
        spot = where;
        box = null;
        phase = Phase.PLACE;
        timer = 0;
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.stopNavigation();
        pack.stopMovement();
        return true;
    }

    /** The inventory slot of the box that has the most of what the bot is short of, or -1. */
    private int shulkerSlot()
    {
        Inventory inv = bot.getInventory();
        int best = -1;
        int bestScore = 0;
        for (int i = 0; i < 36; i++)
        {
            ItemStack stack = inv.getItem(i);
            if (!stack.is(ItemTags.SHULKER_BOXES))
            {
                continue;
            }
            ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
            if (contents == null)
            {
                continue;
            }
            int score = score(contents);
            if (score > bestScore)
            {
                bestScore = score;
                best = i;
            }
        }
        return best;
    }

    /** How many of the things the bot is short of this box has. */
    private int score(ItemContainerContents contents)
    {
        boolean[] has = new boolean[KINDS];
        contents.nonEmptyItemCopyStream().forEach(stack ->
        {
            int kind = kindOf(stack);
            if (kind >= 0)
            {
                has[kind] = true;
            }
        });
        int score = 0;
        for (int kind = 0; kind < KINDS; kind++)
        {
            if (has[kind] && wants(kind))
            {
                score++;
            }
        }
        return score;
    }

    /** True when the bot is short of this kind. A breeze rod counts for wind charges. */
    private boolean wants(int kind)
    {
        if (kind == ARMOR)
        {
            return armorNeeded() && count(ARMOR) == 0;
        }
        if (kind == ROD)
        {
            return count(WIND) <= LOW[WIND] && count(ROD) == 0;
        }
        return count(kind) <= LOW[kind];
    }

    private static int kindOf(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return -1;
        }
        if (stack.is(Items.TOTEM_OF_UNDYING))
        {
            return TOTEM;
        }
        if (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE))
        {
            return GAPPLE;
        }
        if (stack.is(Items.SPLASH_POTION) || stack.is(Items.POTION))
        {
            return POTION;
        }
        if (stack.is(Items.WIND_CHARGE))
        {
            return WIND;
        }
        if (stack.is(Items.ENDER_PEARL))
        {
            return PEARL;
        }
        if (stack.is(Items.FIREWORK_ROCKET))
        {
            return ROCKET;
        }
        if (stack.is(Items.EXPERIENCE_BOTTLE))
        {
            return XP;
        }
        if (stack.is(Items.BREEZE_ROD))
        {
            return ROD;
        }
        if (armorSlotOf(stack) != null)
        {
            return ARMOR;
        }
        return -1;
    }

    /** How many of a kind the bot carries, the offhand and the armour slots included. */
    private int count(int kind)
    {
        Inventory inv = bot.getInventory();
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++)
        {
            ItemStack stack = inv.getItem(i);
            if (kind == ARMOR && i >= 36)
            {
                continue;
            }
            if (kindOf(stack) == kind)
            {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** A free spot next to the bot, as far from the enemy as it gets, with room above it for the lid. */
    private BlockPos findSpot(LivingEntity foe)
    {
        BlockPos feet = bot.blockPosition();
        BlockPos best = null;
        double bestDistance = -1.0D;
        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                if (dx == 0 && dz == 0)
                {
                    continue;
                }
                BlockPos p = feet.offset(dx, 0, dz);
                BlockPos below = p.below();
                if (!bot.level().getBlockState(p).canBeReplaced()
                        || !bot.level().getBlockState(p.above()).isAir()
                        || !bot.level().getBlockState(below).isFaceSturdy(bot.level(), below, Direction.UP))
                {
                    continue;
                }
                double d = foe == null ? 0.0D : foe.distanceToSqr(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D);
                if (d > bestDistance)
                {
                    bestDistance = d;
                    best = p;
                }
            }
        }
        return best;
    }

    /** Walks back to a box that was left out and picks it up the usual way. */
    private void returnForBox(double dist)
    {
        EntityPlayerActionPack pack = bot.getActionPack();
        timer++;
        boolean gone = box == null || !(bot.level().getBlockState(box).getBlock() instanceof ShulkerBoxBlock);
        if (dist < THREAT_RANGE || bot.hurtTime > 0 || bot.getHealth() < 8.0F || gone || timer > 300)
        {
            if (gone)
            {
                lostBox = null;
            }
            note = "could not get back to the box";
            reset(AFTER_FAIL);
            return;
        }
        if (bot.distanceToSqr(Vec3.atCenterOf(box)) > 6.0D)
        {
            pack.setNavGoto(Vec3.atCenterOf(box), BotNavMode.LAND, 1.5D);
            return;
        }
        pack.stopNavigation();
        lostBox = null;
        grabbing = false;
        phase = Phase.BREAK;
        timer = 0;
    }

    // ---- the steps -----------------------------------------------------------------------------------------------

    private void place(EntityPlayerActionPack pack)
    {
        pack.stopMovement();
        if (timer == 0)
        {
            if (!equipBox())
            {
                abandon("no box to place", false);
                return;
            }
        }
        else if (timer == 2)
        {
            pack.lookAt(new Vec3(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D));
        }
        else if (timer == 4)
        {
            Vec3 hit = new Vec3(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
            BlockHitResult target = new BlockHitResult(hit, Direction.UP, spot.below(), false);
            bot.gameMode.useItemOn(bot, bot.level(), bot.getMainHandItem(), InteractionHand.MAIN_HAND, target);
            bot.swing(InteractionHand.MAIN_HAND);
            if (bot.level().getBlockState(spot).getBlock() instanceof ShulkerBoxBlock)
            {
                box = spot;
                phase = Phase.OPEN;
                timer = 0;
                return;
            }
            abandon("could not place the box", false);
            return;
        }
        timer++;
    }

    /** Puts a box with something useful in it in the main hand, through the inventory menu when it is not in the hotbar. */
    private boolean equipBox()
    {
        int slot = shulkerSlot();
        if (slot < 0)
        {
            return false;
        }
        Inventory inv = bot.getInventory();
        if (slot >= 9)
        {
            // Remembered, so that the weapon this pushes out of the hotbar goes back once the box is down or the
            // bot is interrupted; without that a bot hit while it placed a box was left without a weapon in hand.
            unswap();
            swapInv = slot;
            swapHot = inv.getSelectedSlot();
            bot.inventoryMenu.clicked(slot, swapHot, ContainerInput.SWAP, bot);
        }
        else
        {
            inv.setSelectedSlot(slot);
        }
        return bot.getMainHandItem().is(ItemTags.SHULKER_BOXES);
    }

    private void open(EntityPlayerActionPack pack)
    {
        pack.stopMovement();
        Vec3 centre = Vec3.atCenterOf(box);
        if (timer == 0)
        {
            pack.lookAt(centre);
        }
        if (timer >= 3 && timer % 3 == 0)
        {
            if (bot.distanceToSqr(centre) > 20.0D)
            {
                phase = Phase.BREAK;
                timer = 0;
                return;
            }
            BlockHitResult hit = new BlockHitResult(centre, Direction.UP, box, false);
            bot.level().getBlockState(box).useWithoutItem(bot.level(), bot, hit);
            if (bot.containerMenu instanceof ShulkerBoxMenu)
            {
                for (int kind = 0; kind < KINDS; kind++)
                {
                    need[kind] = wants(kind);
                }
                need[WIND] |= need[ROD];
                phase = Phase.TAKE;
                timer = 0;
                takeIndex = 0;
                return;
            }
        }
        if (timer > 24)
        {
            note = "the box would not open";
            phase = Phase.BREAK;
            timer = 0;
            return;
        }
        timer++;
    }

    private void take()
    {
        if (!(bot.containerMenu instanceof ShulkerBoxMenu menu))
        {
            phase = Phase.CLOSE;
            timer = 0;
            return;
        }
        if (timer % 2 == 0)
        {
            while (takeIndex < 27)
            {
                int index = takeIndex++;
                ItemStack stack = menu.getSlot(index).getItem();
                int kind = kindOf(stack);
                if (kind >= 0 && need[kind] && count(kind) < CAP[kind])
                {
                    menu.clicked(index, 0, ContainerInput.QUICK_MOVE, bot);
                    break;
                }
            }
            if (takeIndex >= 27)
            {
                phase = Phase.CLOSE;
                timer = 0;
                return;
            }
        }
        timer++;
    }

    private void close()
    {
        if (bot.containerMenu instanceof ShulkerBoxMenu)
        {
            bot.closeContainer();
        }
        if (count(ROD) > 0 && count(WIND) < 32)
        {
            phase = Phase.CRAFT;
            craftStep = 0;
        }
        else
        {
            phase = Phase.BREAK;
        }
        timer = 0;
    }

    /** Breeze rods into wind charges in the two-by-two grid: one rod makes four. */
    private void craft()
    {
        InventoryMenu menu = bot.inventoryMenu;
        switch (craftStep)
        {
            case 0 ->
            {
                rodSlot = -1;
                Inventory inv = bot.getInventory();
                for (int i = 0; i < 36 && rodSlot < 0; i++)
                {
                    if (inv.getItem(i).is(Items.BREEZE_ROD))
                    {
                        rodSlot = i;
                    }
                }
                if (rodSlot < 0)
                {
                    phase = Phase.BREAK;
                    timer = 0;
                    return;
                }
                menu.clicked(menuId(rodSlot), 0, ContainerInput.PICKUP, bot);
                rodsToPlace = Math.min(menu.getCarried().getCount(), 8);
                craftStep = 1;
            }
            case 1 ->
            {
                if (rodsToPlace > 0)
                {
                    menu.clicked(1, 1, ContainerInput.PICKUP, bot);
                    rodsToPlace--;
                }
                else
                {
                    craftStep = 2;
                }
            }
            case 2 ->
            {
                menu.clicked(0, 0, ContainerInput.QUICK_MOVE, bot);
                craftStep = 3;
            }
            case 3 ->
            {
                if (!menu.getCarried().isEmpty())
                {
                    menu.clicked(menuId(rodSlot), 0, ContainerInput.PICKUP, bot);
                }
                craftStep = 4;
            }
            default ->
            {
                if (!menu.getCarried().isEmpty())
                {
                    bot.getInventory().placeItemBackInInventory(menu.getCarried());
                    menu.setCarried(ItemStack.EMPTY);
                }
                for (int grid = 1; grid <= 4; grid++)
                {
                    if (!menu.getSlot(grid).getItem().isEmpty())
                    {
                        menu.clicked(grid, 0, ContainerInput.QUICK_MOVE, bot);
                    }
                }
                phase = Phase.BREAK;
                timer = 0;
            }
        }
    }

    /** The inventory-menu slot of an inventory slot: hotbar 0-8 is 36-44, the rest keeps its number. */
    private static int menuId(int inventorySlot)
    {
        return inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
    }

    private void breakBox(EntityPlayerActionPack pack)
    {
        pack.stopMovement();
        if (box == null || !(bot.level().getBlockState(box).getBlock() instanceof ShulkerBoxBlock))
        {
            phase = Phase.PICKUP;
            timer = 0;
            return;
        }
        if (timer == 0)
        {
            if (bot.containerMenu instanceof ShulkerBoxMenu)
            {
                bot.closeContainer();
            }
            // The weapon is back in hand for the rest: breaking and picking the box up need nothing in it.
            unswap();
            if (prevSlot >= 0)
            {
                pack.setSlot(prevSlot + 1);
            }
        }
        pack.lookAt(Vec3.atCenterOf(box));
        timer++;
        if (timer >= BREAK_TICKS || (grabbing && timer >= GRAB_TICKS))
        {
            bot.level().destroyBlock(box, true, bot);
            bot.swing(InteractionHand.MAIN_HAND);
            phase = Phase.PICKUP;
            timer = 0;
        }
    }

    private void pickup(EntityPlayerActionPack pack)
    {
        timer++;
        ItemEntity drop = null;
        if (box != null)
        {
            double best = Double.MAX_VALUE;
            for (ItemEntity item : bot.level().getEntitiesOfClass(ItemEntity.class, new AABB(box).inflate(6.0D)))
            {
                if (item.getItem().is(ItemTags.SHULKER_BOXES) && bot.distanceToSqr(item) < best)
                {
                    best = bot.distanceToSqr(item);
                    drop = item;
                }
            }
        }
        if (drop != null && bot.distanceTo(drop) > 1.0F)
        {
            pack.setNavGoto(drop.position(), BotNavMode.LAND, 0.5D);
        }
        if ((drop == null && timer > 5) || timer > 70)
        {
            finish(drop == null ? "done" : "could not pick the box up again");
        }
    }

    // ---- upkeep: armour, potions, mending -------------------------------------------------------------------

    /** Totems a fighter carries, offhand included: a fighter with none left cannot afford a long fight either. */
    private static int totemsOf(net.minecraft.world.entity.player.Player p)
    {
        int total = 0;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
        {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING))
            {
                total += inv.getItem(i).getCount();
            }
        }
        return total;
    }

    private static EquipmentSlot armorSlotOf(ItemStack stack)
    {
        Equippable eq = stack.get(DataComponents.EQUIPPABLE);
        if (eq == null)
        {
            return null;
        }
        EquipmentSlot slot = eq.slot();
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS
                || slot == EquipmentSlot.FEET ? slot : null;
    }

    private static final EquipmentSlot[] ARMOR_SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** How worn a piece is, from 0 (new) to 1 (about to break). An empty slot counts as fully worn. */
    private static double wear(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return 1.0D;
        }
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0)
        {
            return 0.0D;
        }
        return (double) stack.getDamageValue() / stack.getMaxDamage();
    }

    /** True when a worn piece is missing or nearly broken. */
    private boolean armorNeeded()
    {
        for (EquipmentSlot slot : ARMOR_SLOTS)
        {
            if (wear(bot.getItemBySlot(slot)) >= 0.8D)
            {
                return true;
            }
        }
        return false;
    }

    /** Puts a spare piece on over one that is missing or nearly broken, as a player would between hits. */
    private void swapArmor()
    {
        Inventory inv = bot.getInventory();
        for (EquipmentSlot slot : ARMOR_SLOTS)
        {
            ItemStack worn = bot.getItemBySlot(slot);
            double current = wear(worn);
            if (current < 0.8D)
            {
                continue;
            }
            int found = -1;
            double best = current - 0.3D;
            for (int i = 0; i < 36; i++)
            {
                ItemStack stack = inv.getItem(i);
                if (armorSlotOf(stack) == slot && wear(stack) < best)
                {
                    best = wear(stack);
                    found = i;
                }
            }
            if (found >= 0)
            {
                ItemStack spare = inv.getItem(found);
                inv.setItem(found, worn);
                bot.setItemSlot(slot, spare);
                note = "swapped armour";
            }
        }
    }

    /** The inventory slot of a drinkable potion with a buff the bot does not have, or -1. */
    private int buffSlot()
    {
        Inventory inv = bot.getInventory();
        for (int i = 0; i < 36; i++)
        {
            ItemStack stack = inv.getItem(i);
            if (!stack.is(Items.POTION))
            {
                continue;
            }
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents == null)
            {
                continue;
            }
            for (MobEffectInstance effect : contents.getAllEffects())
            {
                Holder<MobEffect> kind = effect.getEffect();
                if ((kind.equals(MobEffects.STRENGTH) || kind.equals(MobEffects.SPEED) || kind.equals(MobEffects.RESISTANCE))
                        && !bot.hasEffect(kind))
                {
                    return i;
                }
            }
        }
        return -1;
    }

    /** Takes an inventory slot into the main hand: the hotbar slot is selected, any other is swapped into the held one. */
    private boolean hold(int slot)
    {
        Inventory inv = bot.getInventory();
        if (slot >= 9)
        {
            unswap();
            swapInv = slot;
            swapHot = inv.getSelectedSlot();
            bot.inventoryMenu.clicked(slot, swapHot, ContainerInput.SWAP, bot);
        }
        else
        {
            bot.getActionPack().setSlot(slot + 1);
        }
        return true;
    }

    /** Where an inventory item was swapped into the hotbar from, so the weapon that was pushed out goes back. */
    private int swapInv = -1;
    private int swapHot = -1;

    /** Puts the hotbar item an earlier {@link #hold} swapped out of the way back where it was. */
    private void unswap()
    {
        if (swapInv >= 9 && swapHot >= 0)
        {
            bot.inventoryMenu.clicked(swapInv, swapHot, ContainerInput.SWAP, bot);
        }
        swapInv = -1;
        swapHot = -1;
    }

    /**
     * Starts a buff potion the bot does not have yet, for the first moments of a fight: a player pots up before the
     * first approach. Only from a good way off, on the ground, and only while the restock is idle.
     *
     * @return true when the bot started drinking, so {@link #tick} has the body from now on
     */
    public boolean prebuff(BotPvpConfig cfg, double dist)
    {
        if (!cfg.restock || phase != Phase.IDLE || bot.tickCount < nextTry || dist < 9.0D || !bot.onGround() || bot.isFallFlying()
                || bot.isInWater() || bot.getHealth() < 10.0F)
        {
            return false;
        }
        prevSlot = bot.getInventory().getSelectedSlot();
        if (startDrink())
        {
            lull = false;
            return true;
        }
        prevSlot = -1;
        return false;
    }

    private boolean startDrink()
    {
        int slot = buffSlot();
        if (slot < 0)
        {
            return false;
        }
        bot.getActionPack().stopNavigation();
        bot.getActionPack().stopMovement();
        drinkSlot = slot;
        phase = Phase.DRINK;
        timer = 0;
        return true;
    }

    private void drink(EntityPlayerActionPack pack)
    {
        pack.stopMovement();
        if (timer == 0)
        {
            hold(drinkSlot);
        }
        else if (timer == 3)
        {
            pack.start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.continuous());
        }
        else if (timer > 40 || (timer > 8 && !bot.isUsingItem()))
        {
            stopUsing();
            nextUpkeep = bot.tickCount + 10;
            note = "drank a potion";
            reset(10);
            return;
        }
        timer++;
    }

    private boolean startMend()
    {
        boolean worn = false;
        for (EquipmentSlot slot : ARMOR_SLOTS)
        {
            ItemStack stack = bot.getItemBySlot(slot);
            if (!stack.isEmpty() && wear(stack) > 0.4D)
            {
                worn = true;
            }
        }
        int bottle = bottleSlot();
        if (!worn || bottle < 0)
        {
            return false;
        }
        bot.getActionPack().stopNavigation();
        bot.getActionPack().stopMovement();
        mendThrown = 0;
        mendLimit = Math.min(8, bot.getInventory().getItem(bottle).getCount());
        phase = Phase.MEND;
        timer = 0;
        return true;
    }

    private int bottleSlot()
    {
        Inventory inv = bot.getInventory();
        for (int i = 0; i < 36; i++)
        {
            if (inv.getItem(i).is(Items.EXPERIENCE_BOTTLE))
            {
                return i;
            }
        }
        return -1;
    }

    /** Throws experience bottles at its own feet, which is how a player mends worn armour. */
    private void mend(EntityPlayerActionPack pack)
    {
        pack.stopMovement();
        if (timer == 0)
        {
            int bottle = bottleSlot();
            if (bottle < 0)
            {
                reset(AFTER_DONE);
                return;
            }
            hold(bottle);
            pack.look(bot.getYRot(), 90.0F);
        }
        else if (timer >= 4 && timer % 5 == 4)
        {
            boolean fixed = true;
            for (EquipmentSlot slot : ARMOR_SLOTS)
            {
                if (!bot.getItemBySlot(slot).isEmpty() && wear(bot.getItemBySlot(slot)) > 0.15D)
                {
                    fixed = false;
                }
            }
            if (fixed || mendThrown >= mendLimit || !bot.getMainHandItem().is(Items.EXPERIENCE_BOTTLE))
            {
                note = "armour mended";
                nextUpkeep = bot.tickCount + 600;
                reset(20);
                return;
            }
            pack.start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.once());
            mendThrown++;
        }
        timer++;
    }

    private void stopUsing()
    {
        bot.getActionPack().start(EntityPlayerActionPack.ActionType.USE, null);
        bot.releaseUsingItem();
    }

    // ---- ending --------------------------------------------------------------------------------------------------

    /**
     * The enemy came close or the bot was hit. Returns true when the bot still has something worth finishing: the box is
     * out, there is a little room, so it grabs it back before it goes.
     */
    private boolean interrupt(double dist)
    {
        if (bot.containerMenu instanceof ShulkerBoxMenu)
        {
            bot.closeContainer();
        }
        boolean boxOut = box != null && bot.level().getBlockState(box).getBlock() instanceof ShulkerBoxBlock;
        if (boxOut && dist > GRAB_RANGE && bot.getHealth() >= 10.0F
                && bot.distanceToSqr(Vec3.atCenterOf(box)) < 25.0D)
        {
            grabbing = true;
            phase = Phase.BREAK;
            timer = 0;
            return true;
        }
        abandon("the enemy came back", true);
        return false;
    }

    private void finish(String why)
    {
        restocks++;
        note = why;
        reset(AFTER_DONE);
    }

    private void abandon(String why, boolean closeFirst)
    {
        if (closeFirst && bot.containerMenu instanceof ShulkerBoxMenu)
        {
            bot.closeContainer();
        }
        if (box != null && bot.level().getBlockState(box).getBlock() instanceof ShulkerBoxBlock)
        {
            lostBox = box;
            lostSince = bot.tickCount;
        }
        note = why;
        reset(AFTER_FAIL);
    }

    private void reset(int wait)
    {
        bot.getActionPack().stopNavigation();
        unswap();
        if (prevSlot >= 0)
        {
            bot.getActionPack().setSlot(prevSlot + 1);
            prevSlot = -1;
        }
        lull = false;
        phase = Phase.IDLE;
        box = null;
        spot = null;
        grabbing = false;
        timer = 0;
        nextTry = bot.tickCount + wait;
    }
}
