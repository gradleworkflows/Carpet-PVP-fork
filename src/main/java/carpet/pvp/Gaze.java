package carpet.pvp;

import carpet.helpers.EntityPlayerActionPack;
import carpet.patches.EntityPlayerMPFake;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** What a bot can see in front of it, and a head that turns at a human's speed. */
public final class Gaze
{
    /** Half of the horizontal and vertical field in which something is seen clearly. */
    public static final float HALF_YAW = 65.0F;
    public static final float HALF_PITCH = 50.0F;

    private Gaze()
    {
    }

    /** Degrees the point is off from where the bot looks, horizontally (signed) and vertically (signed). */
    public static float[] offset(EntityPlayerMPFake bot, Vec3 point)
    {
        Vec3 eye = bot.getEyePosition();
        double dx = point.x - eye.x;
        double dy = point.y - eye.y;
        double dz = point.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Mth.atan2(dy, flat) * 180.0D / Math.PI);
        return new float[] {Mth.wrapDegrees(yaw - bot.getYRot()), pitch - bot.getXRot()};
    }

    /** True while the point is inside the field the bot sees clearly. */
    public static boolean inView(EntityPlayerMPFake bot, Vec3 point)
    {
        float[] off = offset(bot, point);
        return Math.abs(off[0]) <= HALF_YAW && Math.abs(off[1]) <= HALF_PITCH;
    }

    /** Turns the head toward the point by at most {@code maxStep} degrees this tick. */
    public static void turnToward(EntityPlayerMPFake bot, Vec3 point, float maxStep)
    {
        float[] off = offset(bot, point);
        float dyaw = Mth.clamp(off[0], -maxStep, maxStep);
        float dpitch = Mth.clamp(off[1], -maxStep * 0.6F, maxStep * 0.6F);
        EntityPlayerActionPack pack = bot.getActionPack();
        pack.look(bot.getYRot() + dyaw, Mth.clamp(bot.getXRot() + dpitch, -90.0F, 90.0F));
    }
}
