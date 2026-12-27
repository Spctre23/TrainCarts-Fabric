package com.bergerkiller.bukkit.common.internal.logic;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.util.IdentityHashMap;
import java.util.Map;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Entity;

import com.bergerkiller.bukkit.common.conversion.type.HandleConversion;
import com.bergerkiller.bukkit.common.internal.hooks.EntityTrackerEntryHook;
import com.bergerkiller.bukkit.common.internal.hooks.EntityTrackerEntryHook_1_14;
import com.bergerkiller.bukkit.common.wrappers.EntityTracker;
import com.bergerkiller.generated.net.minecraft.server.level.EntityTrackerEntryHandle;
import com.bergerkiller.generated.net.minecraft.server.level.EntityTrackerEntryStateHandle;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.UpdateInterval;

/**
 * Replaces the class of BKCommonLib, which uses a fake Bukkit world to find out what class an
 * entity has. Here that is read from the constants of the EntityTypes class.
 */
class EntityTypingHandler_1_14 extends EntityTypingHandler {
    private final Map<Object, Class<?>> classes = new IdentityHashMap<>();

    @Override
    public void enable() throws IllegalAccessException {
        for (Field field : EntityTypes.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && Modifier.isPublic(field.getModifiers()) && field.getType() == EntityType.class
                    && field.getGenericType() instanceof ParameterizedType type
                    && type.getActualTypeArguments()[0] instanceof Class<?> entityClass) {
                classes.put(field.get(null), entityClass);
            }
        }

        // The constant is for the class that is shared with the client
        classes.put(EntityTypes.PLAYER, net.minecraft.server.level.ServerPlayer.class);
    }

    @Override
    public void disable() {
    }

    @Override
    public Class<?> getClassFromEntityTypes(Object nmsEntityTypesInstance) {
        // Create an entity of types added by other mods
        return classes.computeIfAbsent(nmsEntityTypesInstance, type -> {
            net.minecraft.world.entity.Entity entity = ((EntityType<?>) type).create(
                    CraftServer.getMinecraftServer().overworld(), EntitySpawnReason.LOAD);
            return entity == null ? net.minecraft.world.entity.Entity.class : entity.getClass();
        });
    }

    @Override
    public EntityTrackerEntryHandle createEntityTrackerEntry(EntityTracker entityTracker, Entity entity) {
        ChunkMap chunkMap = (ChunkMap) entityTracker.getRawHandle();
        net.minecraft.world.entity.Entity handle = (net.minecraft.world.entity.Entity) HandleConversion.toEntityHandle(entity);
        EntityType<?> type = handle.getType();
        UpdateInterval updateInterval = type.hasUpdateInterval() ? UpdateInterval.periodic(type.updateInterval()) : UpdateInterval.NEVER;
        EntityTrackerEntryHandle entry = EntityTrackerEntryHandle.createHandle(
                chunkMap.new TrackedEntity(handle, type.clientTrackingRange() * 16, updateInterval, type.trackDeltas()));

        // Set the passengers field to the current passengers
        EntityTrackerEntryStateHandle.T.opt_passengers.set(entry.getState().getRaw(), entity.getPassengers());
        return entry;
    }

    @Override
    public EntityTrackerEntryHook getEntityTrackerEntryHook(Object entityTrackerEntryHandle) {
        return EntityTrackerEntryHook_1_14.get(entityTrackerEntryHandle, EntityTrackerEntryHook_1_14.class);
    }

    @Override
    public Object hookEntityTrackerEntry(Object entityTrackerEntryHandle) {
        return new EntityTrackerEntryHook_1_14().hook(entityTrackerEntryHandle);
    }
}
