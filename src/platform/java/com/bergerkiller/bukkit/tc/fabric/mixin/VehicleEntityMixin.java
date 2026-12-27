package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin {

    @Inject(method = "hurtServer", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/VehicleEntity;setHurtDir(I)V"))
    private void traincarts$onVehicleDamage(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir,
                                            @Local(argsOnly = true) LocalFloatRef damage) {
        float result = CraftEventFactory.vehicleDamage((Entity) (Object) this, source, amount);
        if (result < 0.0F) {
            cir.setReturnValue(false);
        } else {
            damage.set(result);
        }
    }
}
