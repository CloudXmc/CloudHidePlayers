package com.cloudxmc.hideplayers.config;

import com.cloudxmc.hideplayers.util.TextUtil;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

public final class ConfigurationManager implements AutoCloseable {
    private static final List<String> MESSAGE_KEYS = List.of("prefix", "no-permission", "unsupported-sender",
            "help", "status", "state-enabled", "state-disabled", "reload-start", "reload-success",
            "reload-failed", "reload-busy");
    private final Path directory;
    private volatile PluginSettings settings;
    private boolean closed;

    public ConfigurationManager(Path directory) { this.directory = directory; }

    public PluginSettings current() {
        PluginSettings value = settings;
        if (value == null) throw new IllegalStateException("configuration");
        return value;
    }

    public boolean reload() throws IOException, InvalidConfigurationException {
        // 每次读取使用独立 YAML 实例，不与查询事件共享可变配置对象。
        YamlConfiguration config = load("config.yml");
        if (!config.isBoolean("enabled")) throw new InvalidConfigurationException("enabled");
        YamlConfiguration messageConfig = load("messages.yml");
        Map<String, Component> messages = new HashMap<>();
        for (String key : MESSAGE_KEYS) {
            if (!messageConfig.isString(key)) throw new InvalidConfigurationException("messages.yml: " + key);
            messages.put(key, TextUtil.parse(messageConfig.getString(key)));
        }
        PluginSettings replacement = new PluginSettings(config.getBoolean("enabled"), messages);
        synchronized (this) {
            if (closed) return false;
            settings = replacement;
            return true;
        }
    }

    private YamlConfiguration load(String name) throws IOException, InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(directory.resolve(name).toFile());
        return yaml;
    }

    @Override
    public synchronized void close() { closed = true; }
}
