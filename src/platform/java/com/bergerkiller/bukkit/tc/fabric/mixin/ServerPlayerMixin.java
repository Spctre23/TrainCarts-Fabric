package com.bergerkiller.bukkit.tc.fabric.mixin;

import java.util.OptionalInt;

import com.bergerkiller.bukkit.tc.fabric.bridge.EntityBridge;
import com.bergerkiller.bukkit.tc.fabric.bridge.MenuBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.portal.TeleportTransition;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    // The player is replaced by a new one when respawning
    @Inject(method = "restoreFrom(Lnet/minecraft/server/level/ServerPlayer;Z)V", at = @At("HEAD"))
    private void traincarts$moveBukkitEntity(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        CraftEntity entity = ((EntityBridge) oldPlayer).traincarts$getBukkitEntityIfPresent();
        if (entity != null) {
            ((EntityBridge) this).traincarts$setBukkitEntity(entity);
            entity.setHandle((ServerPlayer) (Object) this);
        }
    }

    @WrapMethod(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;")
    private ServerPlayer traincarts$onTeleport(TeleportTransition transition, Operation<ServerPlayer> original) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!self.isRemoved()) {
            transition = CraftEventFactory.playerTeleport(self, transition);
            if (transition == null) {
                return null;
            }
        }
        return original.call(transition);
    }

    @ModifyExpressionValue(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/damagesource/CombatTracker;getDeathMessage()Lnet/minecraft/network/chat/Component;"))
    private Component traincarts$onDeath(Component deathMessage) {
        return CraftEventFactory.playerDeath((ServerPlayer) (Object) this, deathMessage);
    }

    @Inject(method = "initMenu", at = @At("HEAD"))
    private void traincarts$initMenu(AbstractContainerMenu menu, CallbackInfo ci) {
        ((MenuBridge) menu).traincarts$setPlayer((ServerPlayer) (Object) this);
    }

    @Inject(method = "openMenu", at = @At("RETURN"))
    private void traincarts$setMenuTitle(MenuProvider provider, CallbackInfoReturnable<OptionalInt> cir) {
        if (cir.getReturnValue().isPresent()) {
            ((MenuBridge) ((ServerPlayer) (Object) this).containerMenu).setTitle(provider.getDisplayName());
        }
    }

    @Inject(method = "doCloseContainer", at = @At("HEAD"))
    private void traincarts$onCloseMenu(CallbackInfo ci) {
        CraftEventFactory.inventoryClose((ServerPlayer) (Object) this);
    }
}
