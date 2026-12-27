package org.bukkit.craftbukkit.scheduler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

/** Runs tasks at the start of server ticks, or on other threads. Tasks due in the same tick run in the order they were scheduled. */
public class CraftScheduler implements BukkitScheduler {
    private static final long NO_REPEATING = -1;

    private final AtomicInteger lastId = new AtomicInteger();
    private final AtomicInteger threadId = new AtomicInteger();
    private final Map<Integer, CraftTask> tasks = new ConcurrentHashMap<>();
    private final PriorityQueue<CraftTask> pending = new PriorityQueue<>(
            Comparator.comparingLong((CraftTask task) -> task.nextRun).thenComparingInt(CraftTask::getTaskId));
    private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "TrainCarts Scheduler Thread - " + threadId.incrementAndGet());
        thread.setDaemon(true);
        return thread;
    });
    private volatile long currentTick = 0;

    /** Runs all tasks due this tick. Called every tick by the server. */
    public void mainThreadHeartbeat() {
        long tick = ++currentTick;
        List<CraftTask> due = new ArrayList<>();
        synchronized (pending) {
            while (!pending.isEmpty() && pending.peek().nextRun <= tick) {
                due.add(pending.poll());
            }
        }
        for (CraftTask task : due) {
            if (task.cancelled) {
                continue;
            }
            if (task.isSync()) {
                execute(task);
            } else {
                try {
                    executor.execute(() -> execute(task));
                } catch (RejectedExecutionException ex) {
                    tasks.remove(task.getTaskId());
                    continue;
                }
            }
            if (task.period > 0 && !task.cancelled) {
                task.nextRun = tick + task.period;
                synchronized (pending) {
                    pending.add(task);
                }
            } else if (task.isSync()) {
                tasks.remove(task.getTaskId());
            }
        }
    }

    private void execute(CraftTask task) {
        task.running = true;
        try {
            task.run();
        } catch (Throwable t) {
            task.getOwner().getLogger().log(Level.WARNING, "Plugin " + task.getOwner().getDescription().getFullName()
                    + " generated an exception while executing task " + task.getTaskId(), t);
        } finally {
            task.running = false;
            if (!task.isSync() && task.period <= 0) {
                tasks.remove(task.getTaskId());
            }
        }
    }

    /** Stops accepting tasks and waits for running asynchronous tasks to finish */
    public void shutdown() {
        synchronized (pending) {
            pending.clear();
        }
        tasks.clear();
        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private CraftTask schedule(Plugin plugin, Runnable runnable, boolean sync, long delay, long period) {
        if (plugin == null || runnable == null) {
            throw new IllegalArgumentException("Plugin and task cannot be null");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalStateException("Plugin " + plugin.getName() + " attempted to register task while disabled");
        }
        CraftTask task = new CraftTask(this, plugin, runnable, lastId.incrementAndGet(), sync,
                currentTick + Math.max(1, delay), period == NO_REPEATING ? NO_REPEATING : Math.max(1, period));
        tasks.put(task.getTaskId(), task);
        synchronized (pending) {
            pending.add(task);
        }
        return task;
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, Runnable task) {
        return scheduleSyncDelayedTask(plugin, task, 0);
    }

    @Override
    public int scheduleSyncDelayedTask(Plugin plugin, Runnable task, long delay) {
        return schedule(plugin, task, true, delay, NO_REPEATING).getTaskId();
    }

    @Override
    public int scheduleSyncRepeatingTask(Plugin plugin, Runnable task, long delay, long period) {
        return schedule(plugin, task, true, delay, period).getTaskId();
    }

    @Override
    public BukkitTask runTask(Plugin plugin, Runnable task) {
        return runTaskLater(plugin, task, 0);
    }

    @Override
    public BukkitTask runTaskLater(Plugin plugin, Runnable task, long delay) {
        return schedule(plugin, task, true, delay, NO_REPEATING);
    }

    @Override
    public BukkitTask runTaskAsynchronously(Plugin plugin, Runnable task) {
        return schedule(plugin, task, false, 0, NO_REPEATING);
    }

    @Override
    public BukkitTask runTaskTimerAsynchronously(Plugin plugin, Runnable task, long delay, long period) {
        return schedule(plugin, task, false, delay, period);
    }

    @Override
    public void cancelTask(int taskId) {
        CraftTask task = tasks.remove(taskId);
        if (task != null) {
            task.cancelled = true;
            synchronized (pending) {
                pending.remove(task);
            }
        }
    }

    @Override
    public void cancelTasks(Plugin plugin) {
        for (CraftTask task : tasks.values()) {
            if (task.getOwner() == plugin) {
                cancelTask(task.getTaskId());
            }
        }
    }

    @Override
    public boolean isCurrentlyRunning(int taskId) {
        CraftTask task = tasks.get(taskId);
        return task != null && task.running;
    }

    @Override
    public boolean isQueued(int taskId) {
        return tasks.containsKey(taskId);
    }
}
