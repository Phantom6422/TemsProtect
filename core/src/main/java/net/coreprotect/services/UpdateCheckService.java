package net.coreprotect.services;

import org.bukkit.command.CommandSender;

/**
 * Compatibility facade for upstream update-check call sites.
 *
 * <p>TemsProtect release binaries are distributed internally and are not
 * published as GitHub Releases. This class deliberately performs no update
 * notifications or network work.</p>
 */
public final class UpdateCheckService {

    private UpdateCheckService() {
        throw new IllegalStateException("Utility class");
    }

    public static void configure(boolean checkUpdates, String version) {
    }

    public static void reset() {
    }

    public static void clearAlerts() {
    }

    public static void clearConnection(org.bukkit.entity.Player player) {
    }

    public static void notifyOnCommand(CommandSender user, String latestVersion, String latestEdgeVersion,
            boolean communityEdition, Runnable onAlertRecorded) {
        notifyOnCommand(user, latestVersion, latestEdgeVersion, communityEdition, onAlertRecorded, null);
    }

    public static void notifyOnCommand(CommandSender user, String latestVersion, String latestEdgeVersion,
            boolean communityEdition, Runnable onAlertRecorded, Runnable onAlertCleared) {
        // No GitHub Releases are used, so there is nothing to announce.
    }
}
