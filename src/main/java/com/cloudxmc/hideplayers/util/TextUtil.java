package com.cloudxmc.hideplayers.util;

import com.cloudxmc.hideplayers.config.PluginSettings;
import java.util.Arrays;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

public final class TextUtil {
    private static final MiniMessage PARSER = MiniMessage.builder().strict(true).build();
    private TextUtil() { }

    public static Component parse(String text) { return PARSER.deserialize(text); }

    public static void send(CommandSender sender, PluginSettings settings, String key) {
        sender.sendMessage(settings.message("prefix").append(settings.message(key)));
    }

    public static void sendStatus(CommandSender sender, PluginSettings settings) {
        Component state = settings.message(settings.enabled() ? "state-enabled" : "state-disabled");
        Component body = settings.message("status").replaceText(builder -> builder.matchLiteral("{state}").replacement(state));
        sender.sendMessage(settings.message("prefix").append(body));
    }

    /** 多色 RGB 渐变；文本按未解析占位符插入，避免正文被当作标签。 */
    public static Component gradient(String text, String... colors) {
        if (colors.length < 2 || Arrays.stream(colors).anyMatch(color -> !color.matches("#[0-9a-fA-F]{6}"))) {
            throw new IllegalArgumentException("colors");
        }
        return PARSER.deserialize("<gradient:" + String.join(":", colors) + "><body></gradient>",
                Placeholder.unparsed("body", text));
    }

    public static Component cloudGradient(String text) {
        return gradient(text, "#42D3FF", "#A875FF", "#FF88C8");
    }
}
