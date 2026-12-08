package com.cloudxmc.hideplayers.config;

import java.util.Map;
import net.kyori.adventure.text.Component;

/** 整份快照一次性发布，查询线程永远看不到半重载状态。 */
public record PluginSettings(boolean enabled, Map<String, Component> messages) {
    public PluginSettings { messages = Map.copyOf(messages); }
    public Component message(String key) {
        Component value = messages.get(key);
        if (value == null) throw new IllegalArgumentException(key);
        return value;
    }
}
