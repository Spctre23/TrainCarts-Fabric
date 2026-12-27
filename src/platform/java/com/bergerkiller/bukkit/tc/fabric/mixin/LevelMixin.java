package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.LevelBridge;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.LevelStem;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelBridge {
    // Names are those of CraftBukkit, as used by BKCommonLib
    private CraftWorld world;

    @Override
    public CraftWorld getWorld() {
        if (world == null && (Object) this instanceof ServerLevel level) {
            synchronized (this) {
                if (world == null) {
                    world = new CraftWorld(level);
                }
            }
        }
        return world;
    }

    public CraftServer getCraftServer() {
        return (CraftServer) Bukkit.getServer();
    }

    public ResourceKey<LevelStem> getTypeKey() {
        return ResourceKey.create(Registries.LEVEL_STEM, ((Level) (Object) this).dimension().identifier());
    }

    @WrapOperation(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState traincarts$onBlockChanged(LevelChunk chunk, BlockPos pos, BlockState state, int flags, Operation<BlockState> original) {
        BlockState oldState = original.call(chunk, pos, state, flags);
        CraftEventFactory.blockChanged((Level) (Object) this, pos, oldState, state);
        return oldState;
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/level/block/state/BlockState;updateIndirectNeighbourShapes(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;II)V"))
    private void traincarts$onBlockPhysics(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> cir) {
        CraftEventFactory.blockPhysics((Level) (Object) this, pos, state);
    }
}
