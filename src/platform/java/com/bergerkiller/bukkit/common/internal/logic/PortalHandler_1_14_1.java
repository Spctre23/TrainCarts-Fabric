package com.bergerkiller.bukkit.common.internal.logic;

import java.util.Optional;

import com.bergerkiller.bukkit.common.internal.CommonPlugin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.world.level.portal.PortalForcer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

/**
 * Replaces the class of BKCommonLib, which relies on changes CraftBukkit made to the portal logic
 */
class PortalHandler_1_14_1 extends PortalHandler {

    @Override
    public void enable(CommonPlugin plugin) {
    }

    @Override
    public void disable(CommonPlugin plugin) {
    }

    @Override
    public void forceInitialization() {
    }

    private static ServerLevel level(World world) {
        return ((CraftWorld) world).getHandle();
    }

    private static BlockPos pos(Block block) {
        return new BlockPos(block.getX(), block.getY(), block.getZ());
    }

    @Override
    public Block findNetherPortal(Block startBlock, int radius) {
        ServerLevel level = level(startBlock.getWorld());
        // Vanilla searches with a radius of either 16 or 128 blocks
        return new PortalForcer(level).findClosestPortalPosition(pos(startBlock), radius <= 16, level.getWorldBorder())
                .map(pos -> (Block) CraftBlock.at(level, pos)).orElse(null);
    }

    @Override
    public Block createNetherPortal(Block startBlock, BlockFace orientation, Entity initiator) {
        ServerLevel level = level(startBlock.getWorld());
        Direction.Axis axis = switch (orientation == null ? BlockFace.SELF : orientation) {
            case NORTH, SOUTH -> Direction.Axis.X;
            case EAST, WEST -> Direction.Axis.Z;
            default -> level.getRandom().nextBoolean() ? Direction.Axis.X : Direction.Axis.Z;
        };
        Optional<BlockUtil.FoundRectangle> portal = new PortalForcer(level).createPortal(pos(startBlock), axis);
        return portal.map(rectangle -> (Block) CraftBlock.at(level, rectangle.minCorner)).orElse(null);
    }

    @Override
    public void markNetherPortal(Block netherPortalBlock) {
        ServerLevel level = level(netherPortalBlock.getWorld());
        BlockPos pos = pos(netherPortalBlock);
        if (level.getBlockState(pos).is(Blocks.NETHER_PORTAL)) {
            BuiltInRegistries.POINT_OF_INTEREST_TYPE.get(PoiTypes.NETHER_PORTAL).ifPresent(type -> level.getPoiManager().add(pos, type));
        }
    }

    @Override
    public Block findEndPlatform(World world) {
        ServerLevel level = level(world);
        BlockPos floor = ServerLevel.END_SPAWN_POINT.below(2);
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-2, 0, -2), floor.offset(2, 3, 2))) {
            if (!level.getBlockState(pos).is(pos.getY() == floor.getY() ? Blocks.OBSIDIAN : Blocks.AIR)) {
                return null;
            }
        }
        return CraftBlock.at(level, floor);
    }

    @Override
    public Block createEndPlatform(World world, Entity initiator) {
        EndPlatformFeature.createEndPlatform(level(world), ServerLevel.END_SPAWN_POINT.below(), true);
        return CraftBlock.at(level(world), ServerLevel.END_SPAWN_POINT.below(2));
    }

    @Override
    public boolean isMainEndWorld(World world) {
        return level(world).dimension() == Level.END;
    }

    @Override
    public void showEndCredits(Player player) {
        ServerPlayer handle = ((CraftPlayer) player).getHandle();
        handle.isChangingDimension = true;
        handle.unRide();
        handle.level().removePlayerImmediately(handle, net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION);
        if (!handle.wonGame) {
            handle.wonGame = true;
            handle.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, handle.seenCredits ? 0.0F : 1.0F));
            handle.seenCredits = true;
        }
    }
}
