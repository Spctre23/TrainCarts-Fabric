package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.player.PlayerSignOpenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SignBlock.class)
public abstract class SignBlockMixin {

    @WrapWithCondition(method = "useWithoutItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/SignBlock;openTextEdit(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/world/level/block/entity/SignTextSlot;)V"))
    private boolean traincarts$onEditSign(SignBlock block, Player player, SignBlockEntity sign, SignTextSlot slot) {
        return !(player instanceof ServerPlayer serverPlayer) || CraftEventFactory.signOpen(serverPlayer, sign, slot, PlayerSignOpenEvent.Cause.INTERACT);
    }

    @WrapWithCondition(method = "setPlacedBy", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/SignBlock;openTextEdit(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/world/level/block/entity/SignTextSlot;)V"))
    private boolean traincarts$onPlaceSign(SignBlock block, Player player, SignBlockEntity sign, SignTextSlot slot) {
        return !(player instanceof ServerPlayer serverPlayer) || CraftEventFactory.signOpen(serverPlayer, sign, slot, PlayerSignOpenEvent.Cause.PLACE);
    }
}
