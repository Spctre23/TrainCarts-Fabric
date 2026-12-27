package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.FabricEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    // All handlers below run on the server thread: the packet is rescheduled before getting to the injection points

    @Inject(method = "handlePunch", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;resetLastActionTime()V"))
    private void traincarts$onPunch(ServerboundPunchPacket packet, CallbackInfo ci) {
        FabricEvents.onPunch(player);
    }

    @WrapOperation(method = "handleInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;interactOn(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult traincarts$onInteract(ServerPlayer player, Entity entity, InteractionHand hand, Vec3 location, Operation<InteractionResult> original) {
        if (!CraftEventFactory.playerInteractEntity(player, entity, hand, location)) {
            player.containerMenu.sendAllDataToRemote();
            return InteractionResult.FAIL;
        }
        return original.call(player, entity, hand, location);
    }

    @Inject(method = "handleContainerClick", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;suppressRemoteUpdates()V"))
    private void traincarts$onContainerClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (!CraftEventFactory.inventoryClick(player, packet.slotNum(), packet.buttonNum(), packet.containerInput())) {
            player.containerMenu.sendAllDataToRemote();
            ci.cancel();
        }
    }

    @ModifyExpressionValue(method = "handleSetCreativeModeSlot",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hasInfiniteMaterials()Z"))
    private boolean traincarts$onCreativeSlot(boolean allowed, ServerboundSetCreativeModeSlotPacket packet) {
        if (allowed && packet.slotNum() <= 45 && !CraftEventFactory.inventoryCreative(player, packet.slotNum(), packet.itemStack())) {
            player.inventoryMenu.sendAllDataToRemote();
            return false;
        }
        return allowed;
    }

    @ModifyExpressionValue(method = "handlePlayerAbilities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerAbilitiesPacket;isFlying()Z"))
    private boolean traincarts$onToggleFlight(boolean flying) {
        boolean wasFlying = player.getAbilities().flying;
        if (flying != wasFlying && player.getAbilities().mayfly && !CraftEventFactory.playerToggleFlight(player, flying)) {
            // Is applied after the abilities are updated
            player.level().getServer().schedule(player.level().getServer().wrapRunnable(player::onUpdateAbilities));
            return wasFlying;
        }
        return flying;
    }

    @WrapOperation(method = "handlePlayerInput", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;setShiftKeyDown(Z)V"))
    private void traincarts$onToggleSneak(ServerPlayer player, boolean sneaking, Operation<Void> original) {
        if (sneaking == player.isShiftKeyDown() || CraftEventFactory.playerToggleSneak(player, sneaking)) {
            original.call(player, sneaking);
        }
    }

    @WrapMethod(method = "performUnsignedChatCommand")
    private void traincarts$onCommand(String command, Operation<Void> original) {
        String newCommand = CraftEventFactory.playerCommand(player, command);
        if (newCommand != null) {
            original.call(newCommand);
        }
    }

    @WrapMethod(method = "performSignedChatCommand")
    private void traincarts$onSignedCommand(ServerboundChatCommandSignedPacket packet, LastSeenMessages lastSeenMessages, Operation<Void> original) {
        String newCommand = CraftEventFactory.playerCommand(player, packet.command());
        if (packet.command().equals(newCommand)) {
            original.call(packet, lastSeenMessages);
        } else if (newCommand != null) {
            // Signatures are for the original command, and so can't be used
            player.level().getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack(), newCommand);
        }
    }
}
