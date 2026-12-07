package dev.aether.modules.mining;

import dev.aether.modules.gear.GearManager;
import dev.aether.modules.failsafe.FailsafeManager;
import dev.aether.util.ClientUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

/**
 * Local mining helper. The scanner only inspects blocks in the already-loaded
 * client world and reports the nearest target; it never changes position,
 * rotates the player, sends packets, or activates an item ability.
 *
 * F8 retains the original opt-in hold-to-mine behavior. F9 toggles the
 * nearby-ore scanner and may select an AOTE/AOTV already in the hotbar.
 */
public final class MiningAutomationManager {
    private static final String[] TARGET_BLOCKS = {
            // Original Crystal Hollows mining targets.
            "stained_glass", "stained_glass_pane", "wool", "clay",
            "hardened_clay", "stained_hardened_clay", "prismarine",
            // Vanilla ore blocks and common SkyBlock mining blocks.
            "coal_ore", "deepslate_coal_ore", "iron_ore", "deepslate_iron_ore",
            "gold_ore", "deepslate_gold_ore", "diamond_ore", "deepslate_diamond_ore",
            "emerald_ore", "deepslate_emerald_ore", "lapis_ore", "deepslate_lapis_ore",
            "redstone_ore", "deepslate_redstone_ore", "copper_ore", "deepslate_copper_ore",
            "mithril_ore", "titanium_ore", "hard_stone", "gemstone"
    };
    private static final int SCAN_HORIZONTAL_RADIUS = 12;
    private static final int SCAN_VERTICAL_RADIUS = 6;
    private static final int SCAN_INTERVAL_TICKS = 10;
    private static final double AOTE_RECOMMENDATION_RANGE = 8.0;

    private static KeyMapping toggleKey;
    private static KeyMapping scanKey;
    private static boolean registered;
    private static boolean enabled;
    private static boolean scanning;
    private static boolean holdingAttack;
    private static int scanTicks;
    private static BlockPos nearestTarget;
    private static String lastReportedTarget = "";

    private MiningAutomationManager() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }

        KeyMapping.Category category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath("aether", "main"));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Aether: Toggle Mining Assist", GLFW.GLFW_KEY_F8, category));
        scanKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Aether: Toggle Ore Scanner", GLFW.GLFW_KEY_F9, category));

        ClientTickEvents.END_CLIENT_TICK.register(MiningAutomationManager::tick);
        registered = true;
    }

    private static void tick(Minecraft client) {
        if (toggleKey != null) {
            while (toggleKey.consumeClick()) {
                setEnabled(!enabled, client);
            }
        }
        if (scanKey != null) {
            while (scanKey.consumeClick()) {
                setScanning(!scanning, client);
            }
        }

        if (client.player == null || client.level == null || client.options == null
                || client.gui.screen() != null) {
            releaseAttack(client);
            nearestTarget = null;
            return;
        }

        if (scanning && ++scanTicks >= SCAN_INTERVAL_TICKS) {
            scanTicks = 0;
            scanNearbyOres(client);
        }

        if (!enabled || !(client.hitResult instanceof BlockHitResult hit)) {
            releaseAttack(client);
            return;
        }

        BlockState state = client.level.getBlockState(hit.getBlockPos());
        if (isMiningTarget(state)) {
            client.options.keyAttack.setDown(true);
            holdingAttack = true;
        } else {
            releaseAttack(client);
        }
    }

    private static void scanNearbyOres(Minecraft client) {
        BlockPos origin = client.player.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-SCAN_HORIZONTAL_RADIUS, -SCAN_VERTICAL_RADIUS, -SCAN_HORIZONTAL_RADIUS),
                origin.offset(SCAN_HORIZONTAL_RADIUS, SCAN_VERTICAL_RADIUS, SCAN_HORIZONTAL_RADIUS))) {
            if (!client.level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = client.level.getBlockState(pos);
            if (!isMiningTarget(state)) {
                continue;
            }

            double distance = client.player.distanceToSqr(
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos.immutable();
            }
        }

        nearestTarget = best;
        if (best == null) {
            lastReportedTarget = "";
            return;
        }

        String targetId = BuiltInRegistries.BLOCK.getKey(client.level.getBlockState(best).getBlock()).toString();
        String reportKey = targetId + "@" + best.toShortString();
        if (!reportKey.equals(lastReportedTarget)) {
            lastReportedTarget = reportKey;
            double distance = Math.sqrt(bestDistance);
            int aoteSlot = findAoteHotbarSlot(client);
            String abilityHint = distance <= AOTE_RECOMMENDATION_RANGE && aoteSlot >= 0
                    ? " AOTE/AOTV available in hotbar; within typical ability range."
                    : " AOTE/AOTV not ready or target is beyond the 8-block guide range.";
            ClientUtils.sendMessage("Ore nearby: " + prettify(targetId) + " at "
                    + best.toShortString() + " (" + String.format(Locale.ROOT, "%.1f", distance)
                    + " blocks)." + abilityHint, true);
        }
    }

    private static int findAoteHotbarSlot(Minecraft client) {
        if (client.player == null) {
            return -1;
        }
        for (int slot = 0; slot < 9; slot++) {
            var stack = client.player.getInventory().getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
            if (name.contains("aspect of the end") || name.contains("aspect of the void")
                    || name.contains("aote") || name.contains("aotv")) {
                return slot;
            }
        }
        return -1;
    }

    private static String prettify(String id) {
        String path = id.substring(id.indexOf(':') + 1).replace('_', ' ');
        return path.isEmpty() ? id : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    private static boolean isMiningTarget(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (id == null || !"minecraft".equals(id.getNamespace())) {
            return false;
        }

        String path = id.getPath();
        for (String target : TARGET_BLOCKS) {
            if (target.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private static void setEnabled(boolean value, Minecraft client) {
        enabled = value;
        if (!enabled) {
            releaseAttack(client);
        }
        ClientUtils.sendMessage(enabled
                ? "Mining assist enabled. Aim at a supported block; press F8 to stop."
                : "Mining assist disabled.", true);
    }

    private static void setScanning(boolean value, Minecraft client) {
        scanning = value;
        scanTicks = 0;
        nearestTarget = null;
        lastReportedTarget = "";
        if (!scanning) {
            ClientUtils.sendMessage("Ore scanner disabled.", true);
            return;
        }

        int slot = findAoteHotbarSlot(client);
        if (slot >= 0) {
            FailsafeManager.selectHotbarSlot(client, slot);
            ClientUtils.sendMessage("Ore scanner enabled. Selected your AOTE/AOTV in hotbar slot "
                    + (slot + 1) + ". Press F9 to stop scanning.", true);
        } else {
            ClientUtils.sendMessage("Ore scanner enabled. Put an AOTE/AOTV in your hotbar for quick access. Press F9 to stop.", true);
        }
    }

    private static void releaseAttack(Minecraft client) {
        if (holdingAttack && client != null && client.options != null) {
            client.options.keyAttack.setDown(false);
        }
        holdingAttack = false;
    }

    public static boolean isScannerEnabled() {
        return scanning;
    }

    public static BlockPos getNearestTarget() {
        return nearestTarget;
    }

    public static String getScannerStatus() {
        if (!scanning) {
            return "Disabled (F9 to scan nearby ores).";
        }
        return nearestTarget == null
                ? "Scanning loaded blocks within 12 horizontal / 6 vertical blocks."
                : "Nearest ore: " + nearestTarget.toShortString();
    }
}
