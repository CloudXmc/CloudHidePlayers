package com.cloudxmc.hideplayers.listener;

import com.cloudxmc.hideplayers.config.ConfigurationManager;
import com.cloudxmc.hideplayers.lib.PaperPingAdapter;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public final class PingListener implements Listener {
    private final ConfigurationManager configuration;
    public PingListener(ConfigurationManager configuration) { this.configuration = configuration; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onServerListPing(PaperServerListPingEvent event) {
        if (configuration.current().enabled()) PaperPingAdapter.hidePlayers(event);
    }
}
