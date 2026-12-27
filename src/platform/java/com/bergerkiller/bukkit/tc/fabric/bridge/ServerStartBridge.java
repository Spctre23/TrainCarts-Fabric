package com.bergerkiller.bukkit.tc.fabric.bridge;

/** Implemented by MinecraftServer */
public interface ServerStartBridge {
    /**
     * Runs a task on the server thread that is part of starting the server, and can take longer than a tick is
     * allowed to take, such as downloading files. The server watchdog does not stop the server while it runs.
     */
    void traincarts$runStartupTask(Runnable task);
}
