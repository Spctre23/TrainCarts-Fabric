package com.bergerkiller.bukkit.tc.fabric.mixin;

import java.util.List;

import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import net.minecraft.world.level.entity.ChunkEntities;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {
    @Shadow @Final
    private EntityPersistentStorage<?> permanentStorage;

    @Unique
    private ServerLevel traincarts$getLevel() {
        return permanentStorage instanceof EntityStorage storage ? storage.level : null;
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "processPendingLoads", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;put(JLjava/lang/Object;)Ljava/lang/Object;"))
    private void traincarts$onEntitiesLoaded(CallbackInfo ci, @Local ChunkEntities<?> chunk) {
        ServerLevel level = traincarts$getLevel();
        if (level != null) {
            CraftEventFactory.entitiesLoad(level, chunk.getPos().x(), chunk.getPos().z(), (List<Entity>) chunk.getEntities().toList());
        }
    }

    @Inject(method = "processChunkUnload", at = @At("HEAD"))
    private void traincarts$onEntitiesUnload(long chunkKey, CallbackInfoReturnable<Boolean> cir) {
        ServerLevel level = traincarts$getLevel();
        if (level != null && level.entityManager.areEntitiesLoaded(chunkKey)) {
            List<Entity> entities = level.entityManager.sectionStorage.getExistingSectionsInChunk(chunkKey)
                    .flatMap(section -> section.getEntities()).toList();
            CraftEventFactory.entitiesUnload(level, ChunkPos.getX(chunkKey), ChunkPos.getZ(chunkKey), entities);
        }
    }
}
