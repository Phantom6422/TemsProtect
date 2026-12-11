package net.coreprotect.paper;

import java.util.Collection;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

import net.coreprotect.language.Phrase;
import net.coreprotect.platform.IPlatformModule;
import net.coreprotect.platform.PlatformCommand;
import net.coreprotect.utility.Chat;
import net.coreprotect.utility.Color;

/**
 * Paper platform module.
 *
 * <p>Paper plugins register commands through the Brigadier lifecycle API rather
 * than the {@code commands} section of plugin metadata. The existing Bukkit
 * command parser and tab completer are reused through a thin delegate.</p>
 */
public final class PaperModule implements IPlatformModule {

    @Override
    public void setup() {
        // No platform bootstrap is required.
    }

    @Override
    public void registerCommands(Plugin plugin, List<PlatformCommand> commands, CommandExecutor executor,
            TabCompleter completer) {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            for (PlatformCommand command : commands) {
                event.registrar().register(command.name(), "TemsProtect command", command.aliases(),
                        new Handler(command.name(), command.permission(), executor, completer));
            }
        });
    }

    @Override
    public void unregisterCommands() {
        // Paper owns the Brigadier command lifecycle; commands are re-registered
        // when the plugin is enabled again.
    }

    private static final class Handler implements BasicCommand {

        private final String name;
        private final String permission;
        private final Command delegate;
        private final CommandExecutor executor;
        private final TabCompleter completer;

        private Handler(String name, String permission, CommandExecutor executor, TabCompleter completer) {
            this.name = name;
            this.permission = permission;
            this.delegate = new DelegateCommand(name, permission);
            this.executor = executor;
            this.completer = completer;
        }

        @Override
        public void execute(CommandSourceStack source, String[] args) {
            CommandSender sender = source.getSender();
            if (!sender.hasPermission(permission)) {
                Chat.sendMessage(sender, Color.DARK_AQUA + "TemsProtect " + Color.WHITE + "- "
                        + Phrase.build(Phrase.NO_PERMISSION));
                return;
            }
            executor.onCommand(sender, delegate, name, args);
        }

        @Override
        public Collection<String> suggest(CommandSourceStack source, String[] args) {
            String[] suggestionArgs = args.length == 0 ? new String[] { "" } : args;
            Collection<String> suggestions = completer.onTabComplete(source.getSender(), delegate, name, suggestionArgs);
            return suggestions == null ? List.of() : suggestions;
        }

        @Override
        public boolean canUse(CommandSender sender) {
            return sender.hasPermission(permission);
        }

        @Override
        public String permission() {
            return permission;
        }
    }

    /**
     * Minimal Bukkit command used by the existing CoreProtect command parser
     * for its name, permission and usage output. It is never registered with
     * Bukkit's command map.
     */
    private static final class DelegateCommand extends Command {

        private DelegateCommand(String name, String permission) {
            super(name);
            setPermission(permission);
            setDescription("TemsProtect command");
            setUsage("/" + name + " <params>");
        }

        @Override
        public boolean execute(CommandSender sender, String commandLabel, String[] args) {
            return false;
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
            return List.of();
        }
    }
}
