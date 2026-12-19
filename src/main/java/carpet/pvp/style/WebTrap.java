package carpet.pvp.style;

import carpet.patches.EntityPlayerMPFake;
import carpet.pvp.BotPvpConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Cobweb harassment, the way a sword player plays it: the bot keeps dropping cobwebs at the target all the time, not
 * only when a fight is dangerous. Webs go down at the target's feet, in the cells around it, ahead of it when it
 * walks, and in the way between the two when it is further off than the bot can reach, so the target never gets a
 * clean run at the bot and has to keep stepping out of them or cutting through them.
 *
 * <p>It is real placing: the bot has to hold a cobweb, the spot has to be within its reach and be open floor, and
 * never right next to the bot itself. Several webs are up near the target at once, each is taken away again after
 * twenty seconds, and the arena is swept clean after every battle by the data pack. It only runs while the style
 * option {@code sword.webs} is on.</p>
 */
public final class WebTrap
{
    /** How far ahead of the target's walk the web goes, in blocks. */
    private static final double LEAD = 1.6D;
    /** How far from the bot's eye a web can be put down, in blocks. */
    private static final double REACH = 4.5D;
    /** The nearest a web may be put to the bot's own feet, in blocks, so the bot does not web itself. */
    private static final double KEEP_OFF = 2.3D;
    /** Horizontal speed above which a target counts as walking, in blocks per tick. */
    private static final double WALKING = 0.05D;
    /** Ticks between two webs, and the random extra on top of it. */
    private static final int COOLDOWN = 8;
    private static final int JITTER = 7;
    /** Ticks a web stays up before it is taken away: twenty seconds. */
    private static final int LIFE = 400;
    /** How close to the target an older web of the bot's has to be to count as one still in the way, and how many may be. */
    private static final double ACTIVE_RADIUS = 6.0D;
    private static final int MAX_ACTIVE = 5;
    /** The most webs of the bot's kept on the whole level; the oldest go first. */
    private static final int MAX_TOTAL = 40;

    private record Placed(ServerLevel level, BlockPos pos, long expiry)
    {
    }

    private static final List<Placed> PLACED = new ArrayList<>();

    private final EntityPlayerMPFake bot;
    private long next;

    public WebTrap(EntityPlayerMPFake bot)
    {
        this.bot = bot;
    }

    /** One tick of the style; does nothing while the option is off or the moment is wrong. */
    public void tick(BotPvpConfig cfg, LivingEntity target)
    {
        if (!cfg.flag("sword.webs") || target == null || !(bot.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now < next) return;
        // A target in the air is not webbed: the web has to be on the ground where it will land.
        if (!target.onGround() || target.isFallFlying()) return;
        if (bot.isFallFlying() || bot.isUsingItem()) return;

        if (countNear(level, target.position()) >= MAX_ACTIVE)
        {
            next = now + 10;
            return;
        }
        int slot = cobwebSlot();
        if (slot < 0) return;

        Vec3 hitVec = null;
        BlockPos floor = null;
        BlockPos spot = null;
        for (BlockPos candidate : candidates(level, target))
        {
            BlockPos ground = grounded(level, candidate);
            if (ground == null) continue;
            BlockPos cell = ground.above();
            if (cell.distSqr(bot.blockPosition()) < KEEP_OFF * KEEP_OFF) continue;
            if (level.getBlockState(cell).is(Blocks.COBWEB)) continue;
            Vec3 aim = new Vec3(ground.getX() + 0.5D, ground.getY() + 1.0D, ground.getZ() + 0.5D);
            if (bot.getEyePosition().distanceToSqr(aim) > REACH * REACH) continue;
            floor = ground;
            spot = cell;
            hitVec = aim;
            break;
        }
        if (spot == null)
        {
            next = now + 4;
            return;
        }

        Inventory inventory = bot.getInventory();
        int before = inventory.getSelectedSlot();
        inventory.setSelectedSlot(slot);
        InteractionResult result = bot.gameMode.useItemOn(bot, level, inventory.getItem(slot), InteractionHand.MAIN_HAND,
                new BlockHitResult(hitVec, Direction.UP, floor, false));
        inventory.setSelectedSlot(before);
        if (result.consumesAction())
        {
            PLACED.add(new Placed(level, spot, now + LIFE));
            while (PLACED.size() > MAX_TOTAL)
            {
                Placed oldest = PLACED.remove(0);
                if (oldest.level().getBlockState(oldest.pos()).is(Blocks.COBWEB))
                {
                    oldest.level().setBlock(oldest.pos(), Blocks.AIR.defaultBlockState(), 3);
                }
            }
            record(level, spot);
        }
        next = now + COOLDOWN + bot.getRandom().nextInt(JITTER);
    }

    /**
     * The cells a web can go to, best first: where the target is going, where it stands and the cells around it, in a
     * different order each time, and last a cell in the way between the two, for a target out of the bot's reach.
     */
    private List<BlockPos> candidates(ServerLevel level, LivingEntity target)
    {
        RandomSource random = bot.getRandom();
        List<BlockPos> out = new ArrayList<>();
        Vec3 velocity = target.getDeltaMovement();
        double speed = Math.hypot(velocity.x, velocity.z);
        if (speed >= WALKING)
        {
            out.add(BlockPos.containing(target.getX() + velocity.x / speed * LEAD, target.getY(),
                    target.getZ() + velocity.z / speed * LEAD));
        }
        List<BlockPos> around = new ArrayList<>();
        BlockPos at = target.blockPosition();
        around.add(at);
        around.add(at.north());
        around.add(at.south());
        around.add(at.east());
        around.add(at.west());
        for (int i = around.size() - 1; i > 0; i--)
        {
            int j = random.nextInt(i + 1);
            BlockPos swap = around.get(i);
            around.set(i, around.get(j));
            around.set(j, swap);
        }
        out.addAll(around);

        double dx = target.getX() - bot.getX();
        double dz = target.getZ() - bot.getZ();
        double flat = Math.hypot(dx, dz);
        if (flat > 3.0D)
        {
            double step = Math.min(3.4D, flat - 1.0D);
            out.add(BlockPos.containing(bot.getX() + dx / flat * step, bot.getY(), bot.getZ() + dz / flat * step));
        }
        return out;
    }

    /** The solid block under an open cell at the height of the given one, one up or down allowed, or null. */
    private static BlockPos grounded(ServerLevel level, BlockPos pos)
    {
        for (int dy : new int[] {0, -1, 1})
        {
            BlockPos cell = pos.above(dy);
            BlockState there = level.getBlockState(cell);
            if (!(there.isAir() || there.canBeReplaced())) continue;
            BlockPos floor = cell.below();
            if (level.getBlockState(floor).getCollisionShape(level, floor).isEmpty()) continue;
            return floor;
        }
        return null;
    }

    /** How many webs this bot put down are still standing near the given position. */
    private static int countNear(ServerLevel level, Vec3 around)
    {
        int count = 0;
        for (Placed web : PLACED)
        {
            if (web.level() != level) continue;
            if (!level.getBlockState(web.pos()).is(Blocks.COBWEB)) continue;
            double dx = web.pos().getX() + 0.5D - around.x;
            double dy = web.pos().getY() + 0.5D - around.y;
            double dz = web.pos().getZ() + 0.5D - around.z;
            if (dx * dx + dy * dy + dz * dz <= ACTIVE_RADIUS * ACTIVE_RADIUS) count++;
        }
        return count;
    }

    private int cobwebSlot()
    {
        Inventory inventory = bot.getInventory();
        for (int i = 0; i < 9; i++)
        {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.is(Items.COBWEB)) return i;
        }
        return -1;
    }

    /** Tells the data pack where the web went, so it is cleared if the world is closed before it expires. */
    private static void record(ServerLevel level, BlockPos pos)
    {
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
        MinecraftServer server = level.getServer();
        if (server == null) return;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "function dummy:placed_add {x:" + pos.getX() + ",y:" + pos.getY() + ",z:" + pos.getZ() + "}");
    }

    /** Once a tick for the whole server: takes the webs that have run out away, even while no fight is on. */
    public static void sweep(MinecraftServer server)
    {
        if (PLACED.isEmpty()) return;
        Iterator<Placed> it = PLACED.iterator();
        while (it.hasNext())
        {
            Placed web = it.next();
            if (web.level().getGameTime() < web.expiry()) continue;
            if (web.level().getBlockState(web.pos()).is(Blocks.COBWEB))
            {
                web.level().setBlock(web.pos(), Blocks.AIR.defaultBlockState(), 3);
            }
            it.remove();
        }
    }
}
