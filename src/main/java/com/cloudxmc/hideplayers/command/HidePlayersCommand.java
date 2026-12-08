package com.cloudxmc.hideplayers.command;

import com.cloudxmc.hideplayers.config.ConfigurationManager;
import com.cloudxmc.hideplayers.config.PluginSettings;
import com.cloudxmc.hideplayers.util.TextUtil;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class HidePlayersCommand implements CommandExecutor {
    private final ConfigurationManager configuration;
    private final ReloadCommand reload;

    public HidePlayersCommand(ConfigurationManager configuration, ReloadCommand reload) {
        this.configuration = configuration;
        this.reload = reload;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        PluginSettings settings = configuration.current();
        if (!CommandGuard.check(sender, settings)) return true;
        if (args.length != 1) { TextUtil.send(sender, settings, "help"); return true; }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> reload.execute(sender);
            case "status" -> TextUtil.sendStatus(sender, settings);
            default -> TextUtil.send(sender, settings, "help");
        }
        return true;
    }
}
