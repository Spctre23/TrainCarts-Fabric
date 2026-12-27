package com.bergerkiller.bukkit.tc.fabric.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    /** Name is that of CraftBukkit, as used by BKCommonLib */
    public LevelChunk getChunkIfLoaded(int x, int z) {
        return ((ServerLevel) (Object) this).getChunkSource().getChunkNow(x, z);
    }

    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void traincarts$onItemSpawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity item && !item.isRemoved() && !CraftEventFactory.itemSpawn(item)) {
            cir.setReturnValue(false);
        }
    }
}
