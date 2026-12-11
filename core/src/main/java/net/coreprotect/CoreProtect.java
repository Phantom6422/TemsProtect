package net.coreprotect;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import net.coreprotect.command.CommandHandler;
import net.coreprotect.command.TabHandler;
import net.coreprotect.config.ConfigHandler;
import net.coreprotect.language.Phrase;
import net.coreprotect.platform.IPlatformModule;
import net.coreprotect.platform.PlatformCommand;
import net.coreprotect.services.CoreProtectRuntime;
import net.coreprotect.services.PluginInitializationService;
import net.coreprotect.services.ShutdownService;
import net.coreprotect.utility.Chat;
import net.coreprotect.utility.DataFolderMigration;
import net.coreprotect.utility.ErrorReporter;

/**
 * Main class for the CoreProtect plugin
 */
public final class CoreProtect extends JavaPlugin {

    private static CoreProtect instance;
    /**
     * Get the instance of CoreProtect
     *
     * @return This CoreProtect instance
     */
    public static CoreProtect getInstance() {
        return instance;
    }

    private final CoreProtectAPI api = new CoreProtectAPI(this);
    private final List<IPlatformModule> platformModules = new ArrayList<>();
    private volatile CoreProtectRuntime runtime = CoreProtectRuntime.forPlugin(this);

    /**
     * Get the CoreProtect API
     *
     * @return The CoreProtect API
     */
    public CoreProtectAPI getAPI() {
        return api;
    }

    /**
     * Get the instance-scoped CoreProtect runtime.
     *
     * @return The plugin runtime
     */
    public CoreProtectRuntime getRuntime() {
        return runtime;
    }

    @Override
    public void onEnable() {
        // Set plugin instance and data folder path
        instance = this;
        if (this.runtime == null) {
            this.runtime = CoreProtectRuntime.forPlugin(this);
        }
        for (IPlatformModule module : ServiceLoader.load(IPlatformModule.class, this.getClass().getClassLoader())) {
            module.setup();
            this.platformModules.add(module);
        }
        DataFolderMigration.migrateIfNeeded(this);
        ConfigHandler.path = this.getDataFolder().getPath() + File.separator;

        // Initialize plugin using the initialization service
        boolean initialized = PluginInitializationService.initializePlugin(this);

        // Disable plugin if initialization failed
        if (!initialized) {
            Chat.console(Phrase.build(Phrase.ENABLE_FAILED, ConfigHandler.EDITION_NAME));
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        CoreProtectRuntime activeRuntime = this.runtime;
        if (activeRuntime != null) {
            activeRuntime.beginShutdown();
        }
        try {
            ShutdownService.safeShutdown(this);
            ErrorReporter.shutdownAndDrain(2_000L);
        }
        finally {
            unregisterPlatformCommands();
            if (activeRuntime != null) {
                activeRuntime.markEnableFailed();
                activeRuntime.completeLegacyShutdownCleanup();
                CoreProtectRuntime.unbindActive(activeRuntime);
            }
        }
    }

    public void registerPlatformCommands() {
        List<PlatformCommand> commands = List.of(
                new PlatformCommand("temsprotect", "temsprotect.co", List.of("tems")),
                new PlatformCommand("co", "temsprotect.co", List.of()),
                new PlatformCommand("core", "coreprotect.core", List.of()),
                new PlatformCommand("coreprotect", "coreprotect.coreprotect", List.of()));
        for (IPlatformModule module : this.platformModules) {
            module.registerCommands(this, commands, CommandHandler.getInstance(), new TabHandler());
        }
    }

    public void unregisterPlatformCommands() {
        for (IPlatformModule module : this.platformModules) {
            module.unregisterCommands();
        }
    }

    public boolean isAdvancedChestsEnabled() {
        Plugin advancedChests = getServer().getPluginManager().getPlugin("AdvancedChests");
        return advancedChests != null && advancedChests.isEnabled();
    }
}
