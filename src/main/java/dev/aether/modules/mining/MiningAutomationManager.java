package dev.aether.modules.mining;

import dev.aether.util.ClientUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;

/**
 * Opt-in mining assist. It only holds the normal attack input while the
 * player's crosshair is already on a whitelisted mining block. It does not
 * navigate, rotate the camera, send network requests, or load external code.
 */
public final class MiningAutomationManager {
    private static final String[] TARGET_BLOCKS = {
            "stained_glass", "stained_glass_pane",
            "wool", "clay", "hardened_clay", "stained_hardened_clay",
            "prismarine"
    };

    private static KeyMapping toggleKey;
    private static boolean registered;
    private static boolean enabled;
    private static boolean holdingAttack;

    private MiningAutomationManager() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }

        KeyMapping.Category category = new KeyMapping.Category(
                Identifier.fromNamespaceAndPath("aether", "main"));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Aether: Toggle Mining Automation", GLFW.GLFW_KEY_F8, category));

        ClientTickEvents.END_CLIENT_TICK.register(MiningAutomationManager::tick);
        registered = true;
    }

    private static void tick(Minecraft client) {
        if (toggleKey != null) {
            while (toggleKey.consumeClick()) {
                setEnabled(!enabled, client);
            }
        }

        if (!enabled || client.player == null || client.level == null
                || client.gui.screen() != null || !(client.hitResult instanceof BlockHitResult hit)) {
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
                ? "Mining automation enabled. Aim at a supported mining block; press F8 to stop."
                : "Mining automation disabled.", true);
    }

    private static void releaseAttack(Minecraft client) {
        if (holdingAttack && client != null && client.options != null) {
            client.options.keyAttack.setDown(false);
        }
        holdingAttack = false;
    }
}
