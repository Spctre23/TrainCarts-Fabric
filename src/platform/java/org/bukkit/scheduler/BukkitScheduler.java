package org.bukkit.scheduler;

import org.bukkit.plugin.Plugin;

public interface BukkitScheduler {
    int scheduleSyncDelayedTask(Plugin plugin, Runnable task);

    int scheduleSyncDelayedTask(Plugin plugin, Runnable task, long delay);

    int scheduleSyncRepeatingTask(Plugin plugin, Runnable task, long delay, long period);

    BukkitTask runTask(Plugin plugin, Runnable task);

    BukkitTask runTaskLater(Plugin plugin, Runnable task, long delay);

    BukkitTask runTaskAsynchronously(Plugin plugin, Runnable task);

    BukkitTask runTaskTimerAsynchronously(Plugin plugin, Runnable task, long delay, long period);

    void cancelTask(int taskId);

    void cancelTasks(Plugin plugin);

    boolean isCurrentlyRunning(int taskId);

    boolean isQueued(int taskId);
}
