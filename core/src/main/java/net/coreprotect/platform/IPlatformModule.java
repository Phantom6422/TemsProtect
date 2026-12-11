package net.coreprotect.platform;

import java.util.List;

import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;

/**
 * Platform-specific hook for command registration. The Paper module implements
 * this through Paper's Brigadier lifecycle API.
 */
public interface IPlatformModule {

    /**
     * Called during plugin enable before the platform commands are registered.
     */
    void setup();

    /**
     * Registers the TemsProtect commands for the platform.
     */
    default void registerCommands(Plugin plugin, List<PlatformCommand> commands, CommandExecutor executor,
            TabCompleter completer) {
    }

    /**
     * Called during plugin disable.
     */
    default void unregisterCommands() {
    }
}
