package net.coreprotect.services;

import org.bukkit.command.CommandSender;

import net.coreprotect.language.Phrase;
import net.coreprotect.utility.Chat;
import net.coreprotect.utility.Color;

/**
 * Compatibility facade for upstream update-check call sites.
 *
 * <p>TemsProtect performs its own optional GitHub release check through
 * {@link net.coreprotect.thread.NetworkHandler}. This class deliberately does
 * not contact CoreProtect update endpoints or schedule background network
 * work.</p>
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
        if (latestVersion == null || latestVersion.isBlank()) {
            return;
        }
        if (onAlertRecorded != null) {
            onAlertRecorded.run();
        }
        Chat.sendMessage(user, Color.WHITE + "----- " + Color.DARK_AQUA
                + Phrase.build(Phrase.UPDATE_HEADER, "TemsProtect") + Color.WHITE + " -----");
        Chat.sendMessage(user, Color.DARK_AQUA
                + Phrase.build(Phrase.UPDATE_NOTICE, Color.WHITE, "TemsProtect v" + latestVersion));
        Chat.sendMessage(user, Color.DARK_AQUA + Phrase.build(Phrase.LINK_DOWNLOAD, Color.WHITE,
                "https://github.com/Phantom6422/TemsProtect/releases/latest"));
    }
}
