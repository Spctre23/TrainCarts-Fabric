package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.MinecartBridge;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin implements MinecartBridge {
    @Unique
    private static final double TRAINCARTS_DEFAULT_MAX_SPEED = 0.4;
    @Unique
    private double traincarts$maxSpeed = TRAINCARTS_DEFAULT_MAX_SPEED;

    @Override
    public double traincarts$getMaxSpeed() {
        return traincarts$maxSpeed;
    }

    @Override
    public void traincarts$setMaxSpeed(double maxSpeed) {
        traincarts$maxSpeed = maxSpeed;
    }

    @ModifyReturnValue(method = "getMaxSpeed", at = @At("RETURN"))
    private double traincarts$applyMaxSpeed(double maxSpeed) {
        return traincarts$maxSpeed == TRAINCARTS_DEFAULT_MAX_SPEED ? maxSpeed : maxSpeed * (traincarts$maxSpeed / TRAINCARTS_DEFAULT_MAX_SPEED);
    }

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void traincarts$onCollision(Entity entity, CallbackInfo ci) {
        AbstractMinecart self = (AbstractMinecart) (Object) this;
        if (!self.level().isClientSide() && !entity.noPhysics && !self.noPhysics && !self.hasPassenger(entity)
                && !CraftEventFactory.vehicleCollision(self, entity)) {
            ci.cancel();
        }
    }
}
