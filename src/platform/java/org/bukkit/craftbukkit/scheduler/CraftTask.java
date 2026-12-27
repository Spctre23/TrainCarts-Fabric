package org.bukkit.craftbukkit.scheduler;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/** Scheduled task, both for sync and async tasks */
public class CraftTask implements BukkitTask, Runnable {
    // Names of these members are used by BKCommonLib
    private final Runnable task;
    private final Plugin plugin;

    private final CraftScheduler scheduler;
    private final int id;
    private final boolean sync;
    final long period;
    long nextRun;
    volatile boolean cancelled = false;
    volatile boolean running = false;

    CraftTask(CraftScheduler scheduler, Plugin plugin, Runnable task, int id, boolean sync, long nextRun, long period) {
        this.scheduler = scheduler;
        this.plugin = plugin;
        this.task = task;
        this.id = id;
        this.sync = sync;
        this.nextRun = nextRun;
        this.period = period;
    }

    @Override
    public void run() {
        task.run();
    }

    @Override
    public int getTaskId() {
        return id;
    }

    @Override
    public Plugin getOwner() {
        return plugin;
    }

    @Override
    public boolean isSync() {
        return sync;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void cancel() {
        scheduler.cancelTask(id);
    }

    public Class<?> getTaskClass() {
        return task.getClass();
    }
}
