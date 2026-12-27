package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @WrapOperation(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean traincarts$beforePlace(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original,
                                           @Share("replaced") LocalRef<BlockState> replaced, @Share("context") LocalRef<BlockPlaceContext> usedContext) {
        replaced.set(context.getLevel().getBlockState(context.getClickedPos()));
        usedContext.set(context);
        return original.call(item, context, state);
    }

    @Inject(method = "place", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;setPlacedBy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V"))
    private void traincarts$onPlace(BlockPlaceContext placeContext, CallbackInfoReturnable<InteractionResult> cir,
                                    @Share("replaced") LocalRef<BlockState> replaced, @Share("context") LocalRef<BlockPlaceContext> usedContext) {
        BlockPlaceContext context = usedContext.get();
        if (context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof ServerPlayer player) {
            BlockPos pos = context.getClickedPos();
            BlockPos against = context.replacingClickedOnBlock() ? pos : pos.relative(context.getClickedFace().getOpposite());
            if (!CraftEventFactory.blockPlace(level, pos, replaced.get(), against, context.getItemInHand(), player, context.getHand())) {
                level.setBlock(pos, replaced.get(), Block.UPDATE_ALL);
                player.containerMenu.sendAllDataToRemote();
                cir.setReturnValue(InteractionResult.FAIL);
            }
        }
    }
}
