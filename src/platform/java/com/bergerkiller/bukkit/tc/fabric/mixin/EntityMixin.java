package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.EntityBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityBridge {
    // Names are those of CraftBukkit, as used by BKCommonLib
    protected CraftEntity bukkitEntity;
    /** Whether the entity is added to a level */
    public boolean valid;

    @Shadow
    private Entity vehicle;

    @Shadow
    protected abstract void removePassenger(Entity passenger);

    @Override
    public CraftEntity getBukkitEntity() {
        CraftEntity result = bukkitEntity;
        if (result == null) {
            synchronized (this) {
                result = bukkitEntity;
                if (result == null) {
                    bukkitEntity = result = CraftEntity.getEntity((CraftServer) Bukkit.getServer(), (Entity) (Object) this);
                }
            }
        }
        return result;
    }

    @Override
    public CraftEntity traincarts$getBukkitEntityIfPresent() {
        return bukkitEntity;
    }

    @Override
    public void traincarts$setBukkitEntity(CraftEntity entity) {
        bukkitEntity = entity;
    }

    @Override
    public void traincarts$setValid(boolean valid) {
        this.valid = valid;
    }

    // The entity is replaced by a new one when changing dimension
    @Inject(method = "restoreFrom", at = @At("HEAD"))
    private void traincarts$moveBukkitEntity(Entity oldEntity, CallbackInfo ci) {
        CraftEntity entity = ((EntityBridge) oldEntity).traincarts$getBukkitEntityIfPresent();
        if (entity != null) {
            bukkitEntity = entity;
            entity.setHandle((Entity) (Object) this);
        }
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPassenger()Z"))
    private void traincarts$onVehicleEnter(Entity entityToRide, boolean force, boolean sendEventAndTriggers, CallbackInfoReturnable<Boolean> cir) {
        if (!CraftEventFactory.vehicleEnter(entityToRide, (Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
    private void traincarts$onVehicleExit(CallbackInfo ci) {
        Entity oldVehicle = vehicle;
        if (oldVehicle == null) {
            return;
        }

        // As far as event handlers know the entity has already left the vehicle
        vehicle = null;
        boolean allowed = CraftEventFactory.vehicleExit(oldVehicle, (Entity) (Object) this);
        if (vehicle == null) {
            vehicle = oldVehicle;
            if (!allowed) {
                ci.cancel();
            }
        } else {
            // Handler of the event put the entity in another vehicle
            ((EntityMixin) (Object) oldVehicle).removePassenger((Entity) (Object) this);
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "handlePortal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/PortalProcessor;getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/level/portal/TeleportTransition;"))
    private TeleportTransition traincarts$onPortal(TeleportTransition transition) {
        return CraftEventFactory.entityPortal((Entity) (Object) this, transition);
    }
}
