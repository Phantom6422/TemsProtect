package net.coreprotect.services;

import java.io.File;

import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;

import net.coreprotect.CoreProtect;
import net.coreprotect.command.PurgeCommand;
import net.coreprotect.command.CommandRegistration;
import net.coreprotect.command.ui.UiBootstrap;
import net.coreprotect.config.Config;
import net.coreprotect.config.ConfigHandler;
import net.coreprotect.consumer.Consumer;
import net.coreprotect.database.DuckDBRecovery;
import net.coreprotect.language.Language;
import net.coreprotect.language.Phrase;
import net.coreprotect.listener.ListenerHandler;
import net.coreprotect.listener.player.inspector.BaseInspector;
import net.coreprotect.thread.CacheHandler;
import net.coreprotect.thread.NetworkHandler;
import net.coreprotect.thread.Scheduler;
import net.coreprotect.thread.TickTimeMonitor;
import net.coreprotect.utility.Chat;
import net.coreprotect.utility.ChatUtils;
import net.coreprotect.utility.Extensions;
import net.coreprotect.utility.EntitySpawnTracking;
import net.coreprotect.utility.ErrorReporter;
import net.coreprotect.utility.VersionUtils;

/**
 * Service responsible for plugin initialization tasks
 */
public class PluginInitializationService {

    private PluginInitializationService() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Initializes plugin components and configurations
     *
     * @param plugin
     *            The CoreProtect plugin instance
     * @return true if initialization was successful, false otherwise
     */
    public static boolean initializePlugin(CoreProtect plugin) {
        CoreProtectRuntime runtime = plugin != null ? plugin.getRuntime() : null;
        if (runtime == null) {
            runtime = CoreProtectRuntime.forPlugin(plugin);
        }

        boolean start;
        try {
            CoreProtectRuntime.bindActive(runtime);
            ErrorReporter.enable();

            // Load language phrases
            Language.loadPhrases();

            // Capture primary-thread server port and cached license before startup checks
            NetworkHandler.setServerPort(plugin.getServer().getPort());
            NetworkHandler.loadCachedLicense();

            // Perform version checks
            start = VersionCheckService.performVersionChecks();
            if (!start) {
                runtime.markEnableFailed();
                ErrorReporter.abortOnStartupFailure();
                CoreProtectRuntime.unbindActive(runtime);
                return false;
            }

            if (!runtime.beginEnable()) {
                runtime.markEnableFailed();
                ErrorReporter.abortOnStartupFailure();
                CoreProtectRuntime.unbindActive(runtime);
                return false;
            }

            EntitySpawnTracking.clearSession();

            // Initialize core components
            PurgeCommand.resetShutdownCancellation();
            Consumer.initialize();
            DuckDBRecovery.install(runtime);

            // Register commands and UI openers
            UiBootstrap.registerAll();
            registerCommands(plugin);

            // Ensure data directory exists
            createDataDirectory();

            // Initialize configuration
            start = ConfigHandler.performInitialization(true);
            if (start) {
                new ListenerHandler(plugin);

                // Start background services
                startBackgroundServices(plugin);

                runtime.markEnabled();

                // Display startup messages
                displayStartupMessages(plugin);

            }
            else {
                cleanupFailedStartup(runtime);
            }
        }
        catch (Exception e) {
            ErrorReporter.report(e);
            cleanupFailedStartup(runtime);
            return false;
        }
        catch (Error e) {
            cleanupFailedStartup(runtime);
            throw e;
        }

        return start;
    }

    private static void cleanupFailedStartup(CoreProtectRuntime runtime) {
        EntitySpawnTracking.clearSession();
        DuckDBRecovery.shutdown(runtime);
        runtime.markEnableFailed();
        Extensions.stopBackgroundService();
        TickTimeMonitor.shutdown();
        CacheHandler.stopThread(2000L);
        NetworkHandler.stopThreads(2000L);
        UpdateCheckService.reset();
        BaseInspector.shutdown();
        ErrorReporter.abortOnStartupFailure();
        CoreProtectRuntime.unbindActive(runtime);
    }

    /**
     * Registers plugin commands
     *
     * @param plugin
     *            The CoreProtect plugin instance
     */
    private static void registerCommands(CoreProtect plugin) {
        CommandRegistration.register(plugin);
    }

    /**
     * Creates the plugin data directory if it doesn't exist
     */
    private static void createDataDirectory() {
        File dataDirectory = new File(ConfigHandler.path);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * Displays startup messages in the console
     *
     * @param plugin
     *            The CoreProtect plugin instance
     */
    private static void displayStartupMessages(JavaPlugin plugin) {
        PluginDescriptionFile pluginDescription = plugin.getDescription();
        ChatUtils.sendConsoleComponentStartup(Bukkit.getServer().getConsoleSender(), Phrase.build(Phrase.ENABLE_SUCCESS, ConfigHandler.EDITION_NAME));

        if (ConfigHandler.databaseType.isMySQL()) {
            Chat.console(Phrase.build(Phrase.USING_MYSQL));
        }
        else if (ConfigHandler.databaseType.isSQLite()) {
            Chat.console(Phrase.build(Phrase.USING_SQLITE));
        }
        else {
            Chat.console(Phrase.build(Phrase.USING_DATABASE, ConfigHandler.databaseType.getDisplayName()));
        }

        Chat.console("--------------------");
        Chat.console(Phrase.build(Phrase.ENJOY_COREPROTECT, pluginDescription.getName()));
        Chat.console(Phrase.build(Phrase.LINK_DISCORD, "https://github.com/Phantom6422/TemsProtect"));
        Chat.console("--------------------");
    }

    /**
     * Starts background services
     *
     * @param plugin
     *            The CoreProtect plugin instance
     */
    private static void startBackgroundServices(CoreProtect plugin) {
        // Configure update check service and start network handler
        UpdateCheckService.configure(Config.getGlobal().CHECK_UPDATES, VersionUtils.getPluginVersion());
        Scheduler.scheduleSyncDelayedTask(plugin, () -> {
            try {
                NetworkHandler.startThread(new NetworkHandler(true, true));
            }
            catch (Exception e) {
                ErrorReporter.report(e);
            }
        }, 0);

        // Start tick time monitor (only used where native tick timings are unavailable)
        TickTimeMonitor.initialize(plugin);

        // Start cache cleanup thread
        CacheHandler.startThread();

        // Start inspector lookup threads
        BaseInspector.startLookups();

        EntitySpawnTracking.initializeLoadedEntities();
        Consumer.startConsumer();
        Extensions.startBackgroundService();
    }
}
