package carpet.client;

import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;
import main.walksy.lib.api.hud.HudElement;
import main.walksy.lib.core.render.WLGraphics2D;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DummyOutput's panel in WalksyLib: the modes as buttons, the bot's switches and sliders as options, and a
 * stats display that can be moved on the screen. Every change is sent to the bot as the command a player
 * would type ({@code /bot option ...}, {@code /function dummy:...}), so the server stays the one that decides.
 *
 * <p>It is found by WalksyLib through the {@code walksylib} entrypoint in fabric.mod.json, and the panel is
 * opened from Mod Menu (Carpet PVP, configure). The stats display reads what the client can see of the bot:
 * its health, position, speed, hands and armor. What only the server knows, the totems and pearls left in
 * its inventory and its fight counters, is on the Bot stats and Bot inventory buttons.</p>
 */
public final class BotPanel implements WalksyLibApi
{
    private static final String BOT = "DummyOutput";

    // What the panel shows. The defaults are what the aerial mode sets.
    private static boolean aerial = false;
    private static boolean cyclePearl = true;
    private static boolean autoTotem = true;
    private static boolean autoShield = false;
    private static boolean autoFood = true;
    private static boolean shieldPlay = false;
    private static boolean hudOn = true;
    private static int missChance = 12;
    private static int mistakeChance = 10;
    private static int reactionDelay = 5;
    private static int pingTicks = 2;
    private static int targetRange = 64;

    /** The last value sent for each option, so loading the file or saving the panel does not repeat commands. */
    private static final Map<String, String> SENT = new HashMap<>();

    @Override
    public Config define()
    {
        OptionGroup modes = OptionGroup.builder("Modes").expanded(true)
                .option(button("Melee", "function dummy:mode_melee"))
                .option(button("Mace", "function dummy:mode_mace"))
                .option(button("Elytra mace", "function dummy:mode_elytra"))
                .option(button("Aerial mace", "function dummy:mode_aerial"))
                .option(button("Shield", "function dummy:mode_shield"))
                .option(button("Webs", "function dummy:mode_webs"))
                .option(button("Mixed", "function dummy:mode_mixed"))
                .build();

        OptionGroup tools = OptionGroup.builder("Tools").expanded(true)
                .option(button("Spawn bot (mace, expert)", "bot spawn " + BOT + " mace expert"))
                .option(button("Bot inventory", "bot inventory " + BOT))
                .option(button("Bot stats (chat)", "bot stats " + BOT))
                .option(button("Clear cobwebs", "function dummy:clear_webs"))
                .option(Options.ofButton("Apply all settings to the bot", BotPanel::applyAll).build())
                .build();

        OptionGroup switches = OptionGroup.builder("Switches").expanded(true)
                .option(bool("Aerial style (stay in the air)", "mace.aerial", false, () -> aerial, v -> aerial = v))
                .option(bool("Pearl after you when you cycle", "mace.cyclepearl", true, () -> cyclePearl, v -> cyclePearl = v))
                .option(bool("Auto totem", "autototem", true, () -> autoTotem, v -> autoTotem = v))
                .option(bool("Auto shield swap", "autoshield", false, () -> autoShield, v -> autoShield = v))
                .option(bool("Auto food", "autofood", true, () -> autoFood, v -> autoFood = v))
                .option(bool("Shield play", "shieldplay", false, () -> shieldPlay, v -> shieldPlay = v))
                .build();

        OptionGroup feel = OptionGroup.builder("How human he is").expanded(true)
                .option(number("Miss chance (%)", "misschance", 12, 0, 100, 1, () -> missChance, v -> missChance = v))
                .option(number("Mistake chance (%)", "mistakechance", 10, 0, 100, 1, () -> mistakeChance, v -> mistakeChance = v))
                .option(number("Reaction delay (ticks)", "reactiondelay", 5, 0, 40, 1, () -> reactionDelay, v -> reactionDelay = v))
                .option(number("Ping (ticks)", "pingticks", 2, 0, 20, 1, () -> pingTicks, v -> pingTicks = v))
                .option(number("Target range (blocks)", "targetrange", 64, 2, 64, 1, () -> targetRange, v -> targetRange = v))
                .build();

        OptionGroup display = OptionGroup.builder("Stats display").expanded(true)
                .option(Options.ofBoolean("Show the stats display", () -> hudOn, true, v -> hudOn = v).build())
                .option(Options.ofHudSpace("Move the stats display", new StatsHud()).build())
                .build();

        Category category = Category.builder("DummyOutput")
                .group(modes).group(tools).group(switches).group(feel).group(display)
                .build();

        return Config.builder()
                .path(FabricLoader.getInstance().getConfigDir().resolve("carpet-bot-panel.json"))
                .category(category)
                .build();
    }

    // ===== building options =====

    private static Option<Runnable> button(String name, String command)
    {
        return Options.ofButton(name, () -> send(command)).build();
    }

    private static Option<Boolean> bool(String name, String key, boolean def,
            java.util.function.Supplier<Boolean> get, java.util.function.Consumer<Boolean> set)
    {
        return Options.ofBoolean(name, get, def, v ->
        {
            set.accept(v);
            option(key, String.valueOf(v));
        }).build();
    }

    private static Option<Integer> number(String name, String key, int def, int min, int max, int step,
            java.util.function.Supplier<Integer> get, java.util.function.Consumer<Integer> set)
    {
        return Options.<Integer>ofNumber(name, get, def, v ->
        {
            set.accept(v);
            option(key, String.valueOf(v));
        }).range(min, max, step).build();
    }

    // ===== sending to the bot =====

    private static void send(String command)
    {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        client.player.connection.sendCommand(command);
    }

    private static void option(String key, String value)
    {
        if (!value.equals(SENT.put(key, value)))
        {
            send("bot option " + BOT + " " + key + " " + value);
        }
    }

    private static void applyAll()
    {
        SENT.clear();
        option("mace.aerial", String.valueOf(aerial));
        option("mace.cyclepearl", String.valueOf(cyclePearl));
        option("autototem", String.valueOf(autoTotem));
        option("autoshield", String.valueOf(autoShield));
        option("autofood", String.valueOf(autoFood));
        option("shieldplay", String.valueOf(shieldPlay));
        option("misschance", String.valueOf(missChance));
        option("mistakechance", String.valueOf(mistakeChance));
        option("reactiondelay", String.valueOf(reactionDelay));
        option("pingticks", String.valueOf(pingTicks));
        option("targetrange", String.valueOf(targetRange));
    }

    // ===== the stats display =====

    private static AbstractClientPlayer bot()
    {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return null;
        for (AbstractClientPlayer player : client.level.players())
        {
            if (BOT.equals(player.getName().getString())) return player;
        }
        return null;
    }

    private static String armorPercent(AbstractClientPlayer bot, EquipmentSlot slot)
    {
        ItemStack stack = bot.getItemBySlot(slot);
        if (stack.isEmpty()) return "--";
        if (!stack.isDamageableItem()) return "ok";
        int left = stack.getMaxDamage() - stack.getDamageValue();
        return Math.round(100.0F * left / stack.getMaxDamage()) + "%";
    }

    private static List<String> lines()
    {
        List<String> out = new ArrayList<>();
        AbstractClientPlayer bot = bot();
        Minecraft client = Minecraft.getInstance();
        out.add(BOT);
        if (bot == null || client.player == null)
        {
            out.add("not in the world");
            return out;
        }
        double dx = bot.getX() - client.player.getX();
        double dy = bot.getY() - client.player.getY();
        double dz = bot.getZ() - client.player.getZ();
        double mx = bot.getX() - bot.xo;
        double my = bot.getY() - bot.yo;
        double mz = bot.getZ() - bot.zo;
        out.add(String.format("HP %.1f  (+%.1f gold)", bot.getHealth(), bot.getAbsorptionAmount()));
        out.add(String.format("Distance %.1f   Height %+.1f", Math.sqrt(dx * dx + dy * dy + dz * dz), dy));
        out.add(String.format("Speed %.1f b/s   %s", Math.sqrt(mx * mx + my * my + mz * mz) * 20.0D,
                bot.isFallFlying() ? "GLIDING" : bot.onGround() ? "on ground" : "in air"));
        out.add("Hand: " + bot.getMainHandItem().getHoverName().getString());
        ItemStack off = bot.getOffhandItem();
        out.add("Offhand: " + (off.isEmpty() ? "empty" : off.getHoverName().getString()));
        out.add("Armor  H " + armorPercent(bot, EquipmentSlot.HEAD) + "  C " + armorPercent(bot, EquipmentSlot.CHEST)
                + "  L " + armorPercent(bot, EquipmentSlot.LEGS) + "  B " + armorPercent(bot, EquipmentSlot.FEET));
        return out;
    }

    /** The movable display. WalksyLib gives it a corner of the screen and a scale; it draws plain text. */
    private static final class StatsHud implements HudElement
    {
        @Override
        public void render(WLGraphics2D g, float x, float y, float scale, boolean editing)
        {
            Font font = Minecraft.getInstance().font;
            List<String> lines = lines();
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            int row = 0;
            for (String line : lines)
            {
                g.text(font, line, 0, row * 10, row == 0 ? 0xFFFFD35A : 0xFFFFFFFF, true);
                row++;
            }
            g.pose().popMatrix();
        }

        @Override
        public float width(float scale)
        {
            Font font = Minecraft.getInstance().font;
            int widest = 0;
            for (String line : lines())
            {
                widest = Math.max(widest, font.width(line));
            }
            return Math.max(widest, 90) * scale;
        }

        @Override
        public float height(float scale)
        {
            return lines().size() * 10 * scale;
        }

        @Override
        public boolean visible()
        {
            return hudOn;
        }
    }
}
