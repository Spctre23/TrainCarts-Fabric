package com.bergerkiller.bukkit.common.internal;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.plugin.java.JavaPlugin;

import com.bergerkiller.bukkit.common.bases.IntVector2;
import com.bergerkiller.bukkit.common.component.LibraryComponent;
import com.bergerkiller.bukkit.common.events.MultiBlockChangeEvent;
import com.bergerkiller.bukkit.common.events.RegionChangeSource;
import com.bergerkiller.bukkit.common.utils.CommonUtil;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.event.extent.EditSessionEvent;
import com.sk89q.worldedit.extent.AbstractDelegateExtent;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.util.eventbus.Subscribe;
import com.sk89q.worldedit.world.block.BlockStateHolder;

import net.fabricmc.loader.api.FabricLoader;

/** Fires {@link MultiBlockChangeEvent} for the chunks that are changed using the WorldEdit mod */
class CommonRegionChangeTracker implements LibraryComponent {
    private final JavaPlugin plugin;
    private WorldEditListener worldEditListener;

    public CommonRegionChangeTracker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable() {
        if (FabricLoader.getInstance().isModLoaded("worldedit")) {
            try {
                worldEditListener = new WorldEditListener();
                WorldEdit.getInstance().getEventBus().register(worldEditListener);
            } catch (Throwable t) {
                worldEditListener = null;
                plugin.getLogger().log(Level.SEVERE, "Failed to track changes made by WorldEdit", t);
            }
        }
    }

    @Override
    public void disable() {
        if (worldEditListener != null) {
            WorldEdit.getInstance().getEventBus().unregister(worldEditListener);
            worldEditListener = null;
        }
    }

    public static class WorldEditListener {
        private final Map<World, Set<IntVector2>> changes = new HashMap<>();

        @Subscribe
        public void onEditSession(EditSessionEvent event) throws ReflectiveOperationException {
            if (event.getStage() != EditSession.Stage.BEFORE_CHANGE || event.getWorld() == null) {
                return;
            }

            // Is a FabricWorld, which is not part of the WorldEdit API that we compile against
            Object level = event.getWorld().getClass().getMethod("getWorld").invoke(event.getWorld());
            World world = CraftWorld.of((net.minecraft.world.level.Level) level);
            event.setExtent(new ChangeTracker(event.getExtent(), world));
        }

        private void onChange(World world, int chunkX, int chunkZ) {
            synchronized (changes) {
                if (changes.isEmpty()) {
                    CommonUtil.nextTick(this::notifyChanges);
                }
                changes.computeIfAbsent(world, w -> new HashSet<>()).add(new IntVector2(chunkX, chunkZ));
            }
        }

        private void notifyChanges() {
            Map<World, Set<IntVector2>> changed;
            synchronized (changes) {
                changed = new HashMap<>(changes);
                changes.clear();
            }
            if (CommonUtil.hasHandlers(MultiBlockChangeEvent.getHandlerList())) {
                changed.forEach((world, chunks) ->
                        CommonUtil.callEvent(new MultiBlockChangeEvent(RegionChangeSource.WORLDEDIT, world, chunks)));
            }
        }

        private class ChangeTracker extends AbstractDelegateExtent {
            private final World world;

            public ChangeTracker(Extent extent, World world) {
                super(extent);
                this.world = world;
            }

            @Override
            public <T extends BlockStateHolder<T>> boolean setBlock(BlockVector3 position, T block) throws WorldEditException {
                onChange(world, position.x() >> 4, position.z() >> 4);
                return super.setBlock(position, block);
            }
        }
    }
}
