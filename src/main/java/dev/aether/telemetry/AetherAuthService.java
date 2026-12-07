package dev.aether.telemetry;

import dev.aether.modules.irc.IrcManager;

/**
 * Privacy-hardened build: Aether's separate account-linking service is disabled.
 * No login, validation, refresh, or account API requests are made.
 */
public final class AetherAuthService {
    private static volatile String statusDetail = "Account linking disabled in privacy-hardened build.";

    private AetherAuthService() {
    }

    public static void initialize() {
        // Remove any previously saved Aether-only bearer token. This is not a Minecraft session token.
        AetherTokenStore.clear();
        IrcManager.onLoggedOut();
    }

    public static void shutdown() {
    }

    public static AetherAuthState getState() {
        return AetherAuthState.LOGGED_OUT;
    }

    public static boolean isAuthenticated() {
        return false;
    }

    public static String getDiscordId() {
        return "";
    }

    public static String getStatusDetail() {
        return statusDetail;
    }

    public static long getTotalSeconds() {
        return 0L;
    }

    public static void refreshAccount() {
    }

    static void updateTotalSeconds(long seconds) {
    }

    public static void beginLogin() {
        statusDetail = "Account linking is disabled in this privacy-hardened build.";
    }

    public static void cancelLogin() {
        statusDetail = "Account linking is disabled in this privacy-hardened build.";
    }

    public static void logout() {
        AetherTokenStore.clear();
        IrcManager.onLoggedOut();
        statusDetail = "Account linking is disabled in this privacy-hardened build.";
    }

    static void invalidateToken() {
        AetherTokenStore.clear();
    }
}
