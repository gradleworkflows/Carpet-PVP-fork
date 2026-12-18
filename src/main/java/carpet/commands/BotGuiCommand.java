package carpet.commands;

import carpet.pvp.bot.MenuCommands;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.SharedSuggestionProvider.suggest;

/**
 * {@code /bot gui} on Fabric. The tree is Carpet's, the bodies are {@link MenuCommands}, which the
 * Paper plugin calls as well.
 */
public class BotGuiCommand
{
    private BotGuiCommand() {}

    /** {@code /bot inventory [name]}: opens the bot's inventory, hotbar and all, for the player who ran it. */
    private static int inventory(CommandSourceStack source, String name)
    {
        net.minecraft.server.level.ServerPlayer player = source.getPlayer();
        if (player == null)
        {
            source.sendFailure(net.minecraft.network.chat.Component.literal("Only a player can look into a bot's inventory"));
            return 0;
        }
        carpet.patches.EntityPlayerMPFake bot = carpet.pvp.gui.BotInventoryMenu.find(player, name);
        if (bot == null)
        {
            source.sendFailure(net.minecraft.network.chat.Component.literal(name == null ? "There is no bot on this server" : "There is no bot called " + name));
            return 0;
        }
        carpet.pvp.gui.BotInventoryMenu.open(player, bot);
        return 1;
    }

    private static java.util.List<String> botNames(CommandSourceStack source)
    {
        java.util.List<String> names = new java.util.ArrayList<>();
        for (net.minecraft.server.level.ServerPlayer player : source.getServer().getPlayerList().getPlayers())
        {
            if (player instanceof carpet.patches.EntityPlayerMPFake) names.add(player.getName().getString());
        }
        return names;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext)
    {
        LiteralArgumentBuilder<CommandSourceStack> command = literal("bot")
                .then(literal("gui")
                        .executes(c -> MenuCommands.open(c.getSource()))
                        .then(literal("saveas")
                                .then(argument("name", StringArgumentType.word())
                                        .suggests((c, b) -> suggest(MenuCommands.suggestions(c.getSource()), b))
                                        .executes(c -> MenuCommands.saveAs(c.getSource(),
                                                StringArgumentType.getString(c, "name")))))
                        .then(literal("discard").executes(c -> MenuCommands.discard(c.getSource()))))
                .then(literal("inventory")
                        .executes(c -> inventory(c.getSource(), null))
                        .then(argument("name", StringArgumentType.word())
                                .suggests((c, b) -> suggest(botNames(c.getSource()), b))
                                .executes(c -> inventory(c.getSource(), StringArgumentType.getString(c, "name")))));
        dispatcher.register(command);
    }
}