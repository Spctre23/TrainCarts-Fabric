package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.EntityBridge;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
public abstract class EntityCallbacksMixin {

    @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void traincarts$setValid(Entity entity, CallbackInfo ci) {
        ((EntityBridge) entity).traincarts$setValid(true);
    }

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void traincarts$setInvalid(Entity entity, CallbackInfo ci) {
        ((EntityBridge) entity).traincarts$setValid(false);
    }
}
