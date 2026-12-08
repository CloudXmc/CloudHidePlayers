package com.cloudxmc.hideplayers.command;

import com.cloudxmc.hideplayers.config.ConfigurationManager;
import com.cloudxmc.hideplayers.config.PluginSettings;
import com.cloudxmc.hideplayers.util.BootstrapMessages;
import com.cloudxmc.hideplayers.util.TaskScheduler;
import com.cloudxmc.hideplayers.util.TextUtil;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import org.bukkit.command.CommandSender;

public final class ReloadCommand {
    private final ConfigurationManager configuration;
    private final TaskScheduler scheduler;
    private final Logger logger;
    private final BootstrapMessages bootstrap;
    private final AtomicBoolean reloading = new AtomicBoolean();

    public ReloadCommand(ConfigurationManager configuration, TaskScheduler scheduler, Logger logger, BootstrapMessages bootstrap) {
        this.configuration = configuration;
        this.scheduler = scheduler;
        this.logger = logger;
        this.bootstrap = bootstrap;
    }

    public void execute(CommandSender sender) {
        PluginSettings previous = configuration.current();
        if (!reloading.compareAndSet(false, true)) { TextUtil.send(sender, previous, "reload-busy"); return; }
        TextUtil.send(sender, previous, "reload-start");
        boolean accepted = scheduler.runAsync(() -> {
            try {
                if (!configuration.reload()) return;
                PluginSettings current = configuration.current();
                scheduler.runAtSender(sender, () -> TextUtil.send(sender, current, "reload-success"));
            } catch (Exception exception) {
                // 不把堆栈、文件内容或玩家实时对象传入日志。
                logger.warning(bootstrap.get("reload-failed"));
                scheduler.runAtSender(sender, () -> TextUtil.send(sender, previous, "reload-failed"));
            } finally {
                reloading.set(false);
            }
        });
        if (!accepted) reloading.set(false);
    }
}
