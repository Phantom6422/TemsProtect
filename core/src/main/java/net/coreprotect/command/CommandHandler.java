package net.coreprotect.command;

import java.util.Locale;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import net.coreprotect.command.ui.UiBootstrap;
import net.coreprotect.listener.channel.PluginChannelHandshakeListener;

public class CommandHandler implements CommandExecutor {
    private static CommandHandler instance;
    private final CommandRouter router;

    public CommandHandler() {
        UiBootstrap.registerAll();
        this.router = CommandRouter.createDefault();
    }

    public static CommandHandler getInstance() {
        if (instance == null) {
            instance = new CommandHandler();
        }
        return instance;
    }

    @Override
    public boolean onCommand(CommandSender user, Command command, String commandLabel, String[] argumentArray) {
        String commandName = command.getName().toLowerCase(Locale.ROOT);

        if (commandName.equals("core") || commandName.equals("coreprotect") || commandName.equals("co") || commandName.equals("temsprotect") || commandName.equals("tems")) {
            PluginChannelHandshakeListener handshakeListener = PluginChannelHandshakeListener.getInstance();
            if (handshakeListener != null) {
                handshakeListener.verifyNetworkingPermission(user);
            }

            router.execute(user, command, commandLabel, argumentArray);
            return true;
        }

        return false;
    }
}
