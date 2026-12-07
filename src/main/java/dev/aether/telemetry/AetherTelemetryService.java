package dev.aether.telemetry;

/**
 * Privacy-hardened build: no telemetry, playtime heartbeats, or session reporting.
 */
public final class AetherTelemetryService {
    private AetherTelemetryService() {
    }

    public static boolean isActive() {
        return false;
    }

    public static String getPlaytimeSessionToken() {
        return "";
    }

    public static void onModEnabledChanged(boolean enabled) {
    }

    public static void onAuthenticated() {
    }

    public static void onTokenInvalidated() {
    }

    public static void stopForLogout(String token) {
    }

    public static void shutdown() {
    }
}
