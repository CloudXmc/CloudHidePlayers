package com.cloudxmc.hideplayers.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/** 全部调度入口；业务层不直接调用任何服务端调度器。 */
public final class TaskScheduler implements AutoCloseable {
    private final Plugin plugin;
    private final boolean folia;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final Set<TaskHandle> tasks = ConcurrentHashMap.newKeySet();

    public TaskScheduler(Plugin plugin, boolean folia) {
        this.plugin = plugin;
        this.folia = folia;
    }

    public boolean runAsync(Runnable action) {
        return submit(handle -> {
            if (folia) {
                ScheduledTask task = Bukkit.getAsyncScheduler().runNow(plugin, ignored -> execute(handle, action));
                return task::cancel;
            }
            BukkitTask task = Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> execute(handle, action));
            return task::cancel;
        });
    }

    public boolean runAtSender(CommandSender sender, Runnable action) {
        if (sender instanceof Player player) return runAtEntity(player, action, 1L);
        return runGlobal(action);
    }

    public boolean runAtEntity(Player player, Runnable action, long delayTicks) {
        long delay = Math.max(1L, delayTicks);
        return submit(handle -> {
            if (folia) {
                ScheduledTask task = player.getScheduler().runDelayed(plugin,
                        ignored -> execute(handle, action), handle::finish, delay);
                // 实体已经退休时 API 可以返回 null，不能继续持有其引用。
                if (task == null) { handle.finish(); return () -> { }; }
                return task::cancel;
            }
            BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> execute(handle, action), delay);
            return task::cancel;
        });
    }

    public boolean runGlobal(Runnable action) {
        return submit(handle -> {
            if (folia) {
                ScheduledTask task = Bukkit.getGlobalRegionScheduler().run(plugin, ignored -> execute(handle, action));
                return task::cancel;
            }
            BukkitTask task = Bukkit.getScheduler().runTask(plugin, () -> execute(handle, action));
            return task::cancel;
        });
    }

    private boolean submit(Function<TaskHandle, Runnable> factory) {
        if (closed.get()) return false;
        TaskHandle handle = new TaskHandle(() -> tasks.removeIf(TaskHandle::finished));
        tasks.add(handle);
        if (closed.get()) { handle.cancel(); return false; }
        try {
            handle.bind(factory.apply(handle));
            return !closed.get();
        } catch (RuntimeException exception) {
            handle.cancel();
            if (closed.get() || !plugin.isEnabled()) return false;
            throw exception;
        }
    }

    private void execute(TaskHandle handle, Runnable action) {
        try {
            if (!closed.get() && !handle.finished()) action.run();
        } finally {
            handle.finish();
        }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) return;
        tasks.forEach(TaskHandle::cancel);
        tasks.clear();
    }
}
