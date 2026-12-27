package com.bergerkiller.bukkit.tc.attachments.control.light;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;

import com.bergerkiller.bukkit.common.bases.IntVector3;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Shows light by sending (invisible) light blocks to players that are near. The blocks do not
 * exist on the server. Clients calculate what is lit by the light. Only positions with air and
 * water can be a source of light.
 */
class LightAPIControllerBlockImpl extends LightAPIController {
    private final ServerLevel level;
    private final Map<IntVector3, Light> lights = new HashMap<>();

    public LightAPIControllerBlockImpl(World world) {
        this.level = ((CraftWorld) world).getHandle();
    }

    @Override
    public void add(IntVector3 position, int level) {
        Light light = lights.computeIfAbsent(position, Light::new);
        light.levels.add(level);
        light.changed = true;
        schedule();
    }

    @Override
    public void remove(IntVector3 position, int level) {
        Light light = lights.get(position);
        if (light != null) {
            light.levels.remove(Integer.valueOf(level));
            light.changed = true;
            schedule();
        }
    }

    @Override
    public void move(IntVector3 old_position, IntVector3 new_position, int level) {
        add(new_position, level);
        remove(old_position, level);
    }

    @Override
    public void update(IntVector3 position, int old_level, int new_level) {
        remove(position, old_level);
        add(position, new_level);
    }

    @Override
    protected boolean onSync() {
        for (Iterator<Light> iter = lights.values().iterator(); iter.hasNext();) {
            if (!iter.next().sync(level)) {
                iter.remove();
            }
        }

        // Keep going while there are lights: players can come near at any time
        return !lights.isEmpty();
    }

    private static class Light {
        private final BlockPos pos;
        private final List<Integer> levels = new ArrayList<>(1);
        private Set<ServerPlayer> viewers = new HashSet<>();
        private boolean changed = true;

        public Light(IntVector3 position) {
            this.pos = new BlockPos(position.x, position.y, position.z);
        }

        /** Returns false when the light no longer exists */
        public boolean sync(ServerLevel level) {
            Set<ServerPlayer> newViewers = new HashSet<>(level.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(pos), false));
            if (changed || !newViewers.equals(viewers)) {
                BlockState state = level.isLoaded(pos) ? getState(level) : null;
                if (state != null) {
                    ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(pos, state);
                    for (ServerPlayer player : newViewers) {
                        if (changed || !viewers.contains(player)) {
                            player.connection.send(packet);
                        }
                    }
                }
                viewers = newViewers;
                changed = false;
            }
            return !levels.isEmpty();
        }

        private BlockState getState(ServerLevel level) {
            BlockState state = level.getBlockState(pos);
            if (levels.isEmpty()) {
                return state;
            }
            FluidState fluid = state.getFluidState();
            boolean water = state.is(Blocks.WATER) && fluid.isSourceOfType(Fluids.WATER);
            if (!state.isAir() && !water) {
                return state;
            }
            int brightest = 0;
            for (int light : levels) {
                brightest = Math.max(brightest, light);
            }
            return Blocks.LIGHT.defaultBlockState()
                    .setValue(LightBlock.LEVEL, Math.min(15, brightest))
                    .setValue(LightBlock.WATERLOGGED, water);
        }
    }
}
