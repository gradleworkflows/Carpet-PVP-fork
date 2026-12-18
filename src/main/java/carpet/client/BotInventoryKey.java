package carpet.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

/**
 * The key that opens DummyOutput's inventory in play. It is the key that sits where the Spanish layout has
 * the letter ñ, which is the semicolon key of GLFW's layout-independent key codes. It runs the same
 * {@code /bot inventory} command a player can type, so the server does the work.
 */
public final class BotInventoryKey
{
    private static final int KEY = GLFW.GLFW_KEY_SEMICOLON;
    private static final String COMMAND = "bot inventory DummyOutput";

    private static boolean down;

    private BotInventoryKey()
    {
    }

    /** Once a client tick: a press of the key, with nothing else open, opens the inventory. */
    public static void tick(Minecraft client)
    {
        LocalPlayer player = client.player;
        if (player == null)
        {
            down = false;
            return;
        }
        boolean pressed = GLFW.glfwGetKey(client.getWindow().handle(), KEY) == GLFW.GLFW_PRESS;
        boolean fresh = pressed && !down;
        down = pressed;
        // Typing in chat or any other screen is not a press for this.
        if (!fresh || client.gui.screen() != null) return;
        player.connection.sendCommand(COMMAND);
    }
}
