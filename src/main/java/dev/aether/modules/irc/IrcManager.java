package dev.aether.modules.irc;

import dev.aether.config.AetherConfig;
import dev.aether.util.ClientUtils;

/**
 * Privacy-hardened build: Aether IRC is disabled and never opens a socket.
 */
public final class IrcManager {
    private IrcManager() {
    }

    public static boolean isEnabled() {
        return false;
    }

    public static void initialize() {
        AetherConfig.IRC_ENABLED.set(false);
    }

    public static void syncFromConfig() {
        AetherConfig.IRC_ENABLED.set(false);
    }

    public static void setEnabled(boolean enabled) {
        AetherConfig.IRC_ENABLED.set(false);
        AetherConfig.save();
    }

    public static void shutdown() {
    }

    public static void onAuthenticated() {
    }

    public static void onLoggedOut() {
    }

    public static void suspendForRotation() {
    }

    public static void onTokenRotated() {
    }

    public static boolean isConnected() {
        return false;
    }

    public static boolean isRedirecting() {
        return false;
    }

    public static void toggleRedirect() {
        ClientUtils.sendMessage("§eAether IRC is disabled in this privacy-hardened build.", false);
    }

    public static boolean interceptChat(String message) {
        return false;
    }

    public static void sendChat(String message) {
        ClientUtils.sendMessage("§eAether IRC is disabled in this privacy-hardened build.", false);
    }
}
