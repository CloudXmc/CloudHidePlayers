package com.cloudxmc.hideplayers.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.bukkit.plugin.java.JavaPlugin;

/** 配置损坏或组件依赖缺失时，也能从内置资源给出中文日志。 */
public final class BootstrapMessages {
    private final Properties messages = new Properties();

    public BootstrapMessages(JavaPlugin plugin) {
        try (InputStream input = plugin.getResource("bootstrap.properties")) {
            if (input == null) throw new IOException("bootstrap.properties");
            messages.load(new InputStreamReader(input, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    public String get(String key) { return messages.getProperty(key, key); }
}
