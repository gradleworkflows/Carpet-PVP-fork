package carpet.pvp;

import carpet.patches.EntityPlayerMPFake;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Brings bots back instead of losing them for good.
 *
 * <p>Two things end a bot for good in plain Carpet: killing it ({@code /player X kill}, {@code /kill X}),
 * and the world being closed. Here both of them put it back: a killed bot is logged in again a second
 * later with its inventory, position, game mode and combat settings, and the bots standing in the world
 * when it is closed are written to {@code carpet-bot-relog.json} in the world folder and logged in again
 * when it opens. {@code /player X disconnect} is still a real removal and nothing brings that bot back.</p>
 */
public final class BotRelog
{
    private static final Logger LOG = LoggerFactory.getLogger(BotRelog.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE = "carpet-bot-relog.json";
    /** Ticks a killed bot waits before it logs in again, so its first disconnect is over. */
    private static final int KILL_DELAY = 20;
    /** Ticks after the world opens before the saved bots log in. */
    private static final int LOAD_DELAY = 40;
    /** Ticks a bot gets to log in and take its settings before it is given up on. */
    private static final int GIVE_UP = 600;

    /** Turn this off to make a kill final again, as it is without the relog. */
    public static boolean enabled = true;

    private record Saved(String name, String dimension, double x, double y, double z, float yaw, float pitch,
                         String mode, boolean flying, Map<String, String> config)
    {
    }

    private static final class Pending
    {
        final Saved saved;
        final long spawnAt;
        final long giveUpAt;
        boolean spawned;

        Pending(Saved saved, long spawnAt, long giveUpAt)
        {
            this.saved = saved;
            this.spawnAt = spawnAt;
            this.giveUpAt = giveUpAt;
        }
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    private BotRelog()
    {
    }

    // ===== a killed bot =====

    /** Called just before a bot is killed; queues it to log in again. */
    public static void remember(EntityPlayerMPFake bot)
    {
        if (!enabled || bot.isAShadow) return;
        MinecraftServer server = bot.level().getServer();
        if (server == null) return;
        long now = server.getTickCount();
        Loadout.capture(bot);
        PENDING.removeIf(p -> p.saved.name().equals(bot.getGameProfile().name()));
        PENDING.add(new Pending(snapshot(bot), now + KILL_DELAY, now + KILL_DELAY + GIVE_UP));
    }

    // ===== the world closing and opening =====

    /** Writes the bots standing in the world to its folder. Called while the server is stopping. */
    public static void save(MinecraftServer server)
    {
        if (!enabled) return;
        JsonArray array = new JsonArray();
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (player instanceof EntityPlayerMPFake bot && !bot.isAShadow)
            {
                array.add(GSON.toJsonTree(snapshot(bot)));
            }
        }
        try
        {
            Files.writeString(file(server), GSON.toJson(array), StandardCharsets.UTF_8);
            LOG.info("Saved {} bot(s) to log in again when the world opens", array.size());
        }
        catch (Exception e)
        {
            LOG.warn("Could not save the bots of this world: {}", e.getMessage());
        }
    }

    /** Queues the bots saved in the world folder. Called when the server is up. */
    public static void load(MinecraftServer server)
    {
        PENDING.clear();
        if (!enabled) return;
        Path file = file(server);
        if (!Files.exists(file)) return;
        try
        {
            JsonArray array = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonArray();
            long now = server.getTickCount();
            for (JsonElement element : array)
            {
                Saved saved = GSON.fromJson(element, Saved.class);
                if (saved == null || saved.name() == null) continue;
                PENDING.add(new Pending(saved, now + LOAD_DELAY, now + LOAD_DELAY + GIVE_UP));
            }
            LOG.info("{} bot(s) will log in again", PENDING.size());
        }
        catch (Exception e)
        {
            LOG.warn("Could not read the bots of this world: {}", e.getMessage());
        }
    }

    // ===== logging in again =====

    /** Once a tick: logs in the bots that are due and gives the ones that arrived their settings. */
    public static void tick(MinecraftServer server)
    {
        if (PENDING.isEmpty()) return;
        long now = server.getTickCount();
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext())
        {
            Pending pending = it.next();
            Saved saved = pending.saved;
            if (now > pending.giveUpAt)
            {
                LOG.warn("Bot {} did not come back", saved.name());
                it.remove();
                continue;
            }
            ServerPlayer online = server.getPlayerList().getPlayerByName(saved.name());
            if (!pending.spawned)
            {
                if (now < pending.spawnAt || online != null) continue;
                ResourceKey<Level> dimension = dimension(server, saved.dimension());
                GameType mode = GameType.SURVIVAL;
                try
                {
                    mode = GameType.valueOf(saved.mode());
                }
                catch (Exception ignored)
                {
                    // An unknown mode is survival.
                }
                boolean started = EntityPlayerMPFake.createFake(saved.name(), server, new Vec3(saved.x(), saved.y(), saved.z()),
                        saved.yaw(), saved.pitch(), dimension, mode, saved.flying());
                if (!started)
                {
                    LOG.warn("Bot {} could not log in again", saved.name());
                    it.remove();
                    continue;
                }
                pending.spawned = true;
            }
            else if (online instanceof EntityPlayerMPFake bot)
            {
                restore(bot, saved.config());
                Loadout.restore(bot);
                it.remove();
            }
        }
    }

    // ===== what a bot is =====

    private static Saved snapshot(EntityPlayerMPFake bot)
    {
        return new Saved(bot.getGameProfile().name(), bot.level().dimension().toString(),
                bot.getX(), bot.getY(), bot.getZ(), bot.getYRot(), bot.getXRot(),
                bot.gameMode.getGameModeForPlayer().name(), bot.getAbilities().flying, dump(bot.getPvpConfig()));
    }

    private static ResourceKey<Level> dimension(MinecraftServer server, String wanted)
    {
        for (ResourceKey<Level> key : server.levelKeys())
        {
            if (key.toString().equals(wanted)) return key;
        }
        return Level.OVERWORLD;
    }

    /** Every plain setting of the combat config, by field name. */
    private static Map<String, String> dump(BotPvpConfig config)
    {
        Map<String, String> out = new LinkedHashMap<>();
        for (Field field : BotPvpConfig.class.getDeclaredFields())
        {
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) continue;
            Class<?> type = field.getType();
            if (!(type.isPrimitive() || type == String.class || type.isEnum())) continue;
            try
            {
                field.setAccessible(true);
                Object value = field.get(config);
                if (value != null) out.put(field.getName(), value.toString());
            }
            catch (Exception ignored)
            {
                // A setting that cannot be read is left at its default.
            }
        }
        return out;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void restore(EntityPlayerMPFake bot, Map<String, String> saved)
    {
        if (saved == null) return;
        BotPvpConfig config = bot.getPvpConfig();
        for (Map.Entry<String, String> entry : saved.entrySet())
        {
            try
            {
                Field field = BotPvpConfig.class.getDeclaredField(entry.getKey());
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) continue;
                field.setAccessible(true);
                Class<?> type = field.getType();
                String value = entry.getValue();
                if (type == boolean.class) field.setBoolean(config, Boolean.parseBoolean(value));
                else if (type == int.class) field.setInt(config, Integer.parseInt(value));
                else if (type == double.class) field.setDouble(config, Double.parseDouble(value));
                else if (type == float.class) field.setFloat(config, Float.parseFloat(value));
                else if (type == long.class) field.setLong(config, Long.parseLong(value));
                else if (type == String.class) field.set(config, value);
                else if (type.isEnum()) field.set(config, Enum.valueOf((Class<Enum>) type, value));
            }
            catch (Exception ignored)
            {
                // A setting this version no longer has is skipped.
            }
        }
    }

    private static Path file(MinecraftServer server)
    {
        return server.getWorldPath(LevelResource.ROOT).resolve(FILE);
    }
}
