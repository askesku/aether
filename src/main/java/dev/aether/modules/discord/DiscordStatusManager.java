package dev.aether.modules.discord;

/**
 * Privacy-hardened build: screenshot status updates and webhook uploads are disabled.
 */
public final class DiscordStatusManager {
    private DiscordStatusManager() {
    }

    public static void update() {
    }

    public static boolean requestManualStatusUpdate() {
        return false;
    }

    public static void sendFailsafeAlert(String reason, String actionDone) {
    }
}
