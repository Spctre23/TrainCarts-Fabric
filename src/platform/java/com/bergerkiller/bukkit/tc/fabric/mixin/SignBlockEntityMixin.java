package com.bergerkiller.bukkit.tc.fabric.mixin;

import java.util.List;
import java.util.function.UnaryOperator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntityMixin {

    @WrapOperation(method = "updateSignText", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/SignBlockEntity;updateText(Ljava/util/function/UnaryOperator;Lnet/minecraft/world/level/block/entity/SignTextSlot;)Z"))
    private boolean traincarts$onSignChange(SignBlockEntity sign, UnaryOperator<SignText> function, SignTextSlot slot, Operation<Boolean> original,
                                            Player player, SignTextSlot playerSlot, List<FilteredText> lines) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return original.call(sign, function, slot);
        }
        UnaryOperator<SignText> withEvent = text -> CraftEventFactory.signChange(serverPlayer, sign, slot, text, function.apply(text));
        return original.call(sign, withEvent, slot);
    }
}
