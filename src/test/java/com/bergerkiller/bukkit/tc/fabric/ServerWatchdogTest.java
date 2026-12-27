package com.bergerkiller.bukkit.tc.fabric;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;

import com.bergerkiller.bukkit.tc.fabric.bridge.ServerStartBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.ServerWatchdog;
import net.minecraft.util.Util;
import org.junit.Test;
import org.objenesis.ObjenesisStd;

/** Starting the mod can take longer than a tick is allowed to take, for example when files are downloaded */
public class ServerWatchdogTest {
    private static final long MAX_TICK_NANOS = 300_000_000L;

    @Test
    public void watchdogDoesNotStopServerDuringStartup() throws Exception {
        ObjenesisStd objenesis = new ObjenesisStd();
        DedicatedServer server = objenesis.newInstance(DedicatedServer.class);
        set(MinecraftServer.class, server, "running", true);
        long stuckSince = Util.getNanos() - 100 * MAX_TICK_NANOS;
        set(MinecraftServer.class, server, "nextTickTimeNanos", stuckSince);
        assertEquals("Must be unchanged when not starting", stuckSince, server.getNextTickTime());

        ServerWatchdog watchdog = objenesis.newInstance(ServerWatchdog.class);
        set(ServerWatchdog.class, watchdog, "server", server);
        set(ServerWatchdog.class, watchdog, "maxTickTimeNanos", MAX_TICK_NANOS);
        Thread thread = new Thread(watchdog, "Test Watchdog");
        thread.setDaemon(true);

        // The watchdog fails or stops this process when it sees a server that is stuck
        ((ServerStartBridge) server).traincarts$runStartupTask(() -> {
            thread.start();
            sleep(1500);
            assertTrue("The watchdog must still be watching", thread.isAlive());
        });
        assertTrue("The next tick must be now", Util.getNanos() - server.getNextTickTime() < MAX_TICK_NANOS);

        set(MinecraftServer.class, server, "running", false);
        thread.join(5000);
        assertTrue("The watchdog must have ended normally", !thread.isAlive());
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void set(Class<?> type, Object instance, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(instance, value);
    }
}
