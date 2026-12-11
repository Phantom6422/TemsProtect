package net.coreprotect.platform;

import java.util.List;

/**
 * Immutable description of a platform command.
 */
public record PlatformCommand(String name, String permission, List<String> aliases) {

    public PlatformCommand {
        aliases = aliases == null ? List.of() : List.copyOf(aliases);
    }
}
