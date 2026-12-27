package com.bergerkiller.bukkit.tc.attachments.control.light;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

import org.bukkit.World;

import com.bergerkiller.bukkit.common.Task;
import com.bergerkiller.bukkit.common.bases.IntVector3;
import com.bergerkiller.bukkit.tc.TrainCarts;

public abstract class LightAPIController {
    private static final Map<World, LightAPIController> _blockLightControllers = new HashMap<>();
    private static final Map<World, LightAPIController> _skyLightControllers = new HashMap<>();
    private static SyncTask _task;
    private boolean syncPending;

    protected LightAPIController() {
        syncPending = false;
    }

    protected void schedule() {
        if (!syncPending) {
            syncPending = true;
            if (_task == null) {
                _task = new SyncTask();
                if (_task.getPlugin().isEnabled()) {
                    _task.start(1, 1);
                }
            }
        }
    }

    /**
     * Gets a controller instance for a World
     * 
     * @param world The world on which light is manipulated
     * @param skyLight Whether to change the sky light (true) or block light (false)
     * @return controller
     */
    public static LightAPIController get(World world, boolean skyLight) {
        Map<World, LightAPIController> map = skyLight ? _skyLightControllers : _blockLightControllers;
        LightAPIController controller = map.get(world);
        if (controller == null) {
            if (skyLight) {
                TrainCarts.plugin.getLogger().log(Level.WARNING, "Attachment lights of type SKY are not supported, use BLOCK instead");
                controller = LightAPIControllerUnavailable.INSTANCE;
            } else {
                controller = new LightAPIControllerBlockImpl(world);
            }

            map.put(world, controller);
        }
        return controller;
    }

    public static void disableWorld(World world) {
        _blockLightControllers.remove(world);
        _skyLightControllers.remove(world);
    }

    public static void disable() {
        _blockLightControllers.clear();
        _skyLightControllers.clear();
        Task.stop(_task);
        _task = null;
    }

    public abstract void add(IntVector3 position, int level);

    public abstract void remove(IntVector3 position, int level);

    public abstract void move(IntVector3 old_position, IntVector3 new_position, int level);

    public abstract void update(IntVector3 position, int old_level, int new_level);

    protected abstract boolean onSync();

    public final boolean sync() {
        syncPending = false;
        return onSync();
    }

    private static class SyncTask extends Task {
        private int ticksIdle = 0;

        public SyncTask() {
            super(TrainCarts.plugin);
        }

        @Override
        public void run() {
            boolean busy = false;
            for (LightAPIController controller : _blockLightControllers.values()) {
                busy |= controller.sync();
            }
            for (LightAPIController controller : _skyLightControllers.values()) {
                busy |= controller.sync();
            }
            if (busy) {
                ticksIdle = 0;
            } else if (++ticksIdle > 100) {
                stop();
                _task = null;
            }
        }
    }
}
