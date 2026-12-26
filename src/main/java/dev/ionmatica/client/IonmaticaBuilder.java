package dev.ionmatica.client;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.screen.slot.SlotActionType;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Optional Litematica/Baritone bridge. Both integrations are reflective so
 * Ionmatica remains loadable without either optional mod installed.
 */
public final class IonmaticaBuilder {
    private static final int SCAN_RADIUS = 20;
    private static final int SCAN_VERTICAL = 16;
    private static final int MAX_QUEUE = 4000;
    private static final List<BlockPos> queue = new ArrayList<>();
    private static int tick;
    private static boolean running;
    private static boolean litematicaFound;
    private static boolean baritoneFound;
    private static String detail = "Waiting for Litematica";
    private static BlockPos lastPathTarget;
    private static int pathCooldown;

    private IonmaticaBuilder() {}

    public static boolean isRunning() { return running; }
    public static void toggle() { running = !running; detail = running ? "Scanning placement" : "Paused"; }
    public static void stop() { running = false; detail = "Stopped"; }
    public static String getDetail() { return detail; }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (pathCooldown > 0) pathCooldown--;
        if (++tick % 20 == 0) refreshQueue(client);
        if (!running) return;
        if (queue.isEmpty()) {
            detail = litematicaFound ? "No missing blocks nearby" : "Litematica not detected";
            return;
        }

        BlockPos target = queue.get(0);
        if (client.world.getBlockState(target).equals(getSchematicState(target))) {
            queue.remove(0);
            return;
        }

        Item item = getSchematicState(target).getBlock().asItem();
        if (item == null || item == net.minecraft.item.Items.AIR) {
            queue.remove(0);
            return;
        }
        int hotbar = findItem(client.player.getInventory(), item);
        if (hotbar < 0) {
            int inventorySlot = findInventoryItem(client.player.getInventory(), item);
            if (inventorySlot >= 0) {
                int hotbarSlot = client.player.getInventory().getSelectedSlot();
                client.interactionManager.clickSlot(0, inventorySlot, hotbarSlot, SlotActionType.SWAP, client.player);
                hotbar = hotbarSlot;
            }
        }
        if (hotbar < 0) {
            detail = "Missing: " + item.getName().getString();
            return;
        }
        client.player.getInventory().setSelectedSlot(hotbar);

        if (client.player.getBlockPos().getSquaredDistance(target) > 25.0) {
            detail = "Walking to " + target.getX() + ", " + target.getY() + ", " + target.getZ();
            if (pathCooldown == 0 || !target.equals(lastPathTarget)) {
                requestBaritone(target.up());
                lastPathTarget = target.toImmutable();
                pathCooldown = 60;
            }
            return;
        }
        if (placeNormally(client, target)) {
            detail = "Placing " + getSchematicState(target).getBlock().getName().getString();
            refreshQueueSoon();
        } else {
            detail = "Waiting for a reachable placement face";
        }
    }

    private static int refreshDelay;
    private static void refreshQueueSoon() { refreshDelay = 1; }

    private static void refreshQueue(MinecraftClient client) {
        if (refreshDelay > 0) refreshDelay--;
        if (refreshDelay > 0 && !queue.isEmpty()) return;
        Object schematicWorld = getLitematicaWorld();
        litematicaFound = schematicWorld != null;
        if (schematicWorld == null) {
            queue.clear();
            IonmaticaState.setProgress(0, 0, "Litematica not detected");
            return;
        }

        queue.clear();
        BlockPos center = client.player.getBlockPos();
        int total = 0;
        for (int y = Math.max(client.world.getBottomY(), center.getY() - SCAN_VERTICAL);
             y <= Math.min(client.world.getTopYInclusive(), center.getY() + SCAN_VERTICAL); y++) {
            for (int x = center.getX() - SCAN_RADIUS; x <= center.getX() + SCAN_RADIUS; x++) {
                for (int z = center.getZ() - SCAN_RADIUS; z <= center.getZ() + SCAN_RADIUS; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState wanted = readSchematicState(schematicWorld, pos);
                    if (wanted == null || wanted.isAir() || wanted.isOf(Blocks.STRUCTURE_VOID)) continue;
                    total++;
                    if (!client.world.getBlockState(pos).equals(wanted) && queue.size() < MAX_QUEUE) {
                        queue.add(pos.toImmutable());
                    }
                }
            }
        }
        queue.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ()))));
        IonmaticaState.setProgress(Math.max(0, total - queue.size()), total,
                queue.isEmpty() ? "Area complete" : (litematicaFound ? "Placement detected" : "Scanning"));
        detail = queue.size() + " blocks remaining nearby";
    }

    private static BlockState getSchematicState(BlockPos pos) {
        return readSchematicState(getLitematicaWorld(), pos);
    }

    private static Object getLitematicaWorld() {
        try {
            Class<?> handler = Class.forName("fi.dy.masa.litematica.world.SchematicWorldHandler");
            for (Method method : handler.getMethods()) {
                if (method.getName().equals("getSchematicWorld") && method.getParameterCount() == 0) {
                    return method.invoke(null);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static BlockState readSchematicState(Object schematicWorld, BlockPos pos) {
        if (schematicWorld == null) return null;
        try {
            Method method = schematicWorld.getClass().getMethod("getBlockState", BlockPos.class);
            Object result = method.invoke(schematicWorld, pos);
            return result instanceof BlockState state ? state : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int findItem(PlayerInventory inventory, Item item) {
        for (int i = 0; i < 9; i++) if (inventory.getStack(i).isOf(item)) return i;
        return -1;
    }

    private static int findInventoryItem(PlayerInventory inventory, Item item) {
        for (int i = 9; i < inventory.size(); i++) if (inventory.getStack(i).isOf(item)) return i;
        return -1;
    }

    private static boolean placeNormally(MinecraftClient client, BlockPos target) {
        World world = client.world;
        for (Direction side : Direction.values()) {
            BlockPos support = target.offset(side);
            BlockState supportState = world.getBlockState(support);
            if (supportState.isAir() || supportState.isReplaceable()) continue;
            Direction hitSide = side.getOpposite();
            Vec3d hit = Vec3d.ofCenter(support).add(
                    hitSide.getOffsetX() * 0.499, hitSide.getOffsetY() * 0.499, hitSide.getOffsetZ() * 0.499);
            BlockHitResult result = new BlockHitResult(hit, hitSide, support, false);
            if (client.player.getEyePos().squaredDistanceTo(hit) > 25.0) continue;
            // Temporarily aim at the schematic target. Litematica's own
            // interaction-manager mixin can then intercept this click for Easy Place.
            // If Easy Place is disabled or unavailable, the support-face click below
            // is processed as an ordinary vanilla placement.
            float oldYaw = client.player.getYaw();
            float oldPitch = client.player.getPitch();
            Vec3d look = Vec3d.ofCenter(target).subtract(client.player.getEyePos());
            double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
            float yaw = (float) (MathHelper.atan2(look.z, look.x) * (180.0 / Math.PI)) - 90.0F;
            float pitch = (float) (-(MathHelper.atan2(look.y, horizontal) * (180.0 / Math.PI)));
            client.player.setYaw(yaw);
            client.player.setPitch(pitch);
            boolean accepted;
            try {
                accepted = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, result).isAccepted();
            } finally {
                client.player.setYaw(oldYaw);
                client.player.setPitch(oldPitch);
            }
            if (accepted) {
                client.player.swingHand(Hand.MAIN_HAND);
                return true;
            }
        }
        return false;
    }

    private static void requestBaritone(BlockPos target) {
        try {
            Class<?> api = Class.forName("baritone.api.BaritoneAPI");
            Object provider = api.getMethod("getProvider").invoke(null);
            Object baritone = provider.getClass().getMethod("getPrimaryBaritone").invoke(provider);
            Object process = baritone.getClass().getMethod("getCustomGoalProcess").invoke(baritone);
            Class<?> goalClass = Class.forName("baritone.api.pathing.goals.GoalBlock");
            Object goal = goalClass.getConstructor(int.class, int.class, int.class)
                    .newInstance(target.getX(), target.getY(), target.getZ());
            process.getClass().getMethod("setGoalAndPath", Class.forName("baritone.api.pathing.goals.Goal"))
                    .invoke(process, goal);
            baritoneFound = true;
        } catch (Throwable ignored) {
            baritoneFound = false;
        }
    }
}
