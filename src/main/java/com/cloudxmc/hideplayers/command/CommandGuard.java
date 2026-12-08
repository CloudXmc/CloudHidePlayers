package com.cloudxmc.hideplayers.command;

import com.cloudxmc.hideplayers.config.PluginSettings;
import com.cloudxmc.hideplayers.util.TextUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.RemoteConsoleCommandSender;
import org.bukkit.entity.Player;

final class CommandGuard {
    static final String PERMISSION = "cloudhideplayers.admin";
    private CommandGuard() { }

    static boolean check(CommandSender sender, PluginSettings settings) {
        if (!sender.hasPermission(PERMISSION)) {
            TextUtil.send(sender, settings, "no-permission");
            return false;
        }
        if (!(sender instanceof Player || sender instanceof ConsoleCommandSender || sender instanceof RemoteConsoleCommandSender)) {
            TextUtil.send(sender, settings, "unsupported-sender");
            return false;
        }
        return true;
    }
}
