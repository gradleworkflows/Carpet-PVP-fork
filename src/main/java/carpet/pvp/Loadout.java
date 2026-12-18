package carpet.pvp;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The classic death of a practice bot: it drops everything where it dies, and when it is back it has what it
 * had in every slot (hotbar, inventory, armor and offhand) the moment before it died. The copy is kept in
 * memory per bot name, so it lasts for the session.
 */
public final class Loadout
{
    /** When off, a bot dies the way the world's rules say and comes back with whatever it is given. */
    public static boolean enabled = true;

    private static final Map<String, List<ItemStack>> LAST = new HashMap<>();

    private Loadout()
    {
    }

    /** Remembers what the bot carries. An empty inventory never replaces a remembered one. */
    public static void capture(EntityPlayerMPFake bot)
    {
        if (!enabled || bot.isAShadow) return;
        Inventory inv = bot.getInventory();
        List<ItemStack> copy = new ArrayList<>();
        boolean any = false;
        for (int i = 0; i < inv.getContainerSize(); i++)
        {
            ItemStack stack = inv.getItem(i).copy();
            any |= !stack.isEmpty();
            copy.add(stack);
        }
        if (any)
        {
            LAST.put(bot.getGameProfile().name(), copy);
        }
    }

    /** Puts the remembered items back into the same slots. */
    public static void restore(EntityPlayerMPFake bot)
    {
        if (!enabled) return;
        List<ItemStack> saved = LAST.get(bot.getGameProfile().name());
        if (saved == null) return;
        Inventory inv = bot.getInventory();
        int n = Math.min(saved.size(), inv.getContainerSize());
        for (int i = 0; i < n; i++)
        {
            inv.setItem(i, saved.get(i).copy());
        }
        bot.inventoryMenu.broadcastChanges();
    }
}
