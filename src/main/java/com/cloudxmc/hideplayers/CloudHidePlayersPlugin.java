package com.cloudxmc.hideplayers;

import com.cloudxmc.hideplayers.command.HidePlayersCommand;
import com.cloudxmc.hideplayers.command.HidePlayersCompleter;
import com.cloudxmc.hideplayers.command.ReloadCommand;
import com.cloudxmc.hideplayers.config.ConfigurationManager;
import com.cloudxmc.hideplayers.lib.PaperPingAdapter;
import com.cloudxmc.hideplayers.listener.PingListener;
import com.cloudxmc.hideplayers.util.BootstrapMessages;
import com.cloudxmc.hideplayers.util.PlatformSupport;
import com.cloudxmc.hideplayers.util.TaskScheduler;
import org.bukkit.command.PluginCommand;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public final class CloudHidePlayersPlugin extends JavaPlugin {
    private ConfigurationManager configuration;
    private TaskScheduler scheduler;

    @Override
    public void onEnable() {
        // 只在启用早期探测一次；后续调度只使用缓存值。
        boolean folia = PlatformSupport.detectFolia();
        BootstrapMessages bootstrap = new BootstrapMessages(this);
        try {
            PaperPingAdapter.checkAvailable();
            saveResourceIfMissing("config.yml");
            saveResourceIfMissing("messages.yml");
            configuration = new ConfigurationManager(getDataFolder().toPath());
            configuration.reload();
            scheduler = new TaskScheduler(this, folia);
            PluginCommand command = getCommand("hideplayers");
            if (command == null) throw new IllegalStateException("plugin.yml: hideplayers");
            ReloadCommand reload = new ReloadCommand(configuration, scheduler, getLogger(), bootstrap);
            command.setExecutor(new HidePlayersCommand(configuration, reload));
            command.setTabCompleter(new HidePlayersCompleter());
            getServer().getPluginManager().registerEvents(new PingListener(configuration), this);
            getLogger().info(bootstrap.get(folia ? "enabled-folia" : "enabled-paper"));
        } catch (LinkageError exception) {
            getLogger().severe(bootstrap.get("missing-api"));
            getServer().getPluginManager().disablePlugin(this);
        } catch (Exception exception) {
            getLogger().severe(bootstrap.get("startup-failed"));
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private void saveResourceIfMissing(String name) {
        if (!getDataFolder().toPath().resolve(name).toFile().isFile()) saveResource(name, false);
    }

    @Override
    public void onDisable() {
        if (configuration != null) configuration.close();
        if (scheduler != null) scheduler.close();
        HandlerList.unregisterAll(this);
        configuration = null;
        scheduler = null;
    }
}
