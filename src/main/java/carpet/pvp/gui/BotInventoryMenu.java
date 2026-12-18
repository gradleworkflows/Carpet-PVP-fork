package carpet.pvp.gui;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * A window onto what a bot carries, laid out the way a player's own inventory is: the three rows of the
 * main inventory on top and the hotbar under them, then a row with the helmet, chestplate, leggings,
 * boots and the offhand. It is the bot's real inventory, not a copy, so an item moved here is moved in
 * the bot's hands.
 */
public final class BotInventoryMenu extends ChestMenu
{
    private static final int ROWS = 5;

    private BotInventoryMenu(int containerId, Inventory viewer, EntityPlayerMPFake bot)
    {
        super(MenuType.GENERIC_9x5, containerId, viewer, new View(bot), ROWS);
    }

    /** Opens the bot's inventory for the player. */
    public static void open(ServerPlayer viewer, EntityPlayerMPFake bot)
    {
        viewer.openMenu(new SimpleMenuProvider((containerId, inventory, player) ->
                new BotInventoryMenu(containerId, inventory, bot),
                Component.literal(bot.getName().getString() + "'s inventory")));
    }

    /** The bot with that name, or the first bot of the server when no name is given; null when there is none. */
    public static EntityPlayerMPFake find(ServerPlayer viewer, String name)
    {
        EntityPlayerMPFake first = null;
        for (ServerPlayer player : viewer.level().getServer().getPlayerList().getPlayers())
        {
            if (!(player instanceof EntityPlayerMPFake bot)) continue;
            if (name != null && bot.getName().getString().equalsIgnoreCase(name)) return bot;
            if (first == null) first = bot;
        }
        return name == null ? first : null;
    }

    /** The layout: 0-26 main inventory, 27-35 hotbar, 36-39 helmet to boots, 40 offhand, the rest unused. */
    private static final class View implements Container
    {
        private static final int SIZE = ROWS * 9;
        private static final int MAIN = 27;
        private static final int HOTBAR_END = 36;
        private static final EquipmentSlot[] WORN = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};

        private final EntityPlayerMPFake bot;

        View(EntityPlayerMPFake bot)
        {
            this.bot = bot;
        }

        /** The slot of the bot's inventory a place in the window stands for, or -1 for worn items and unused places. */
        private static int inventorySlot(int slot)
        {
            if (slot < MAIN) return slot + 9;
            if (slot < HOTBAR_END) return slot - MAIN;
            return -1;
        }

        /** The worn slot a place in the window stands for, or null. */
        private static EquipmentSlot wornSlot(int slot)
        {
            int index = slot - HOTBAR_END;
            return index >= 0 && index < WORN.length ? WORN[index] : null;
        }

        @Override
        public int getContainerSize()
        {
            return SIZE;
        }

        @Override
        public boolean isEmpty()
        {
            for (int i = 0; i < SIZE; i++)
            {
                if (!getItem(i).isEmpty()) return false;
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot)
        {
            int real = inventorySlot(slot);
            if (real >= 0) return bot.getInventory().getItem(real);
            EquipmentSlot worn = wornSlot(slot);
            return worn == null ? ItemStack.EMPTY : bot.getItemBySlot(worn);
        }

        @Override
        public ItemStack removeItem(int slot, int amount)
        {
            int real = inventorySlot(slot);
            if (real >= 0) return bot.getInventory().removeItem(real, amount);
            EquipmentSlot worn = wornSlot(slot);
            return worn == null ? ItemStack.EMPTY : bot.getItemBySlot(worn).split(amount);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot)
        {
            int real = inventorySlot(slot);
            if (real >= 0) return bot.getInventory().removeItemNoUpdate(real);
            EquipmentSlot worn = wornSlot(slot);
            if (worn == null) return ItemStack.EMPTY;
            ItemStack previous = bot.getItemBySlot(worn);
            bot.setItemSlot(worn, ItemStack.EMPTY);
            return previous;
        }

        @Override
        public void setItem(int slot, ItemStack stack)
        {
            int real = inventorySlot(slot);
            if (real >= 0)
            {
                bot.getInventory().setItem(real, stack);
                return;
            }
            EquipmentSlot worn = wornSlot(slot);
            if (worn != null) bot.setItemSlot(worn, stack);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack)
        {
            // The places after the offhand are only there to fill the window.
            return slot < HOTBAR_END + WORN.length;
        }

        @Override
        public void setChanged()
        {
        }

        @Override
        public boolean stillValid(Player player)
        {
            return !bot.isRemoved();
        }

        @Override
        public void clearContent()
        {
        }
    }
}
