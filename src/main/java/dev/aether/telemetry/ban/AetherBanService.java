package dev.aether.telemetry.ban;

/**
 * Privacy-hardened build: detect nothing for remote reporting and never upload ban reports.
 */
public final class AetherBanService {
    private AetherBanService() {
    }

    public static void onPlayDisconnect(
            String serverAddress,
            String disconnectReason,
            BanDisconnectContext context,
            boolean playSessionEstablished,
            boolean intentionalDisconnect
    ) {
    }

    public static void observeSimulatedBanScreen(String screenText, long screenKey) {
    }

    public static void shutdown() {
    }
}
