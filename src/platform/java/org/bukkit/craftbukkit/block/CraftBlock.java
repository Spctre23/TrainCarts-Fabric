package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.legacy.CraftLegacy;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;

public class CraftBlock implements org.bukkit.block.Block {
    private final Level world;
    private final BlockPos position;

    public CraftBlock(LevelAccessor world, BlockPos position) {
        this.world = (Level) world;
        this.position = position.immutable();
    }

    public static CraftBlock at(LevelAccessor world, BlockPos position) {
        return new CraftBlock(world, position);
    }

    public org.bukkit.craftbukkit.CraftWorld getCraftWorld() {
        return (org.bukkit.craftbukkit.CraftWorld) getWorld();
    }

    public BlockPos getPosition() {
        return position;
    }

    public net.minecraft.world.level.block.state.BlockState getBlockState() {
        return world.getBlockState(position);
    }

    public Level getLevel() {
        return world;
    }

    @Override
    public byte getData() {
        return CraftLegacy.toLegacyData(getBlockState());
    }

    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(getBlockState());
    }

    @Override
    public void setBlockData(BlockData data) {
        setState(((CraftBlockData) data).getState(), true);
    }

    boolean setState(net.minecraft.world.level.block.state.BlockState state, boolean applyPhysics) {
        return world.setBlock(position, state, applyPhysics ? Block.UPDATE_ALL : Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
    }

    @Override
    public org.bukkit.block.Block getRelative(int modX, int modY, int modZ) {
        return new CraftBlock(world, position.offset(modX, modY, modZ));
    }

    @Override
    public org.bukkit.block.Block getRelative(BlockFace face) {
        return getRelative(face, 1);
    }

    @Override
    public org.bukkit.block.Block getRelative(BlockFace face, int distance) {
        return getRelative(face.getModX() * distance, face.getModY() * distance, face.getModZ() * distance);
    }

    @Override
    public Material getType() {
        return CraftMagicNumbers.getMaterial(getBlockState().getBlock());
    }

    @Override
    public void setType(Material type) {
        Block block = CraftMagicNumbers.getBlock(type);
        if (block == null) {
            throw new IllegalArgumentException(type + " is not a block");
        }
        setState(block.defaultBlockState(), true);
    }

    @Override
    public byte getLightLevel() {
        return (byte) world.getMaxLocalRawBrightness(position);
    }

    @Override
    public World getWorld() {
        return CraftWorld.of(world);
    }

    @Override
    public int getX() {
        return position.getX();
    }

    @Override
    public int getY() {
        return position.getY();
    }

    @Override
    public int getZ() {
        return position.getZ();
    }

    @Override
    public Location getLocation() {
        return new Location(getWorld(), getX(), getY(), getZ());
    }

    @Override
    public Chunk getChunk() {
        return getWorld().getChunkAt(this);
    }

    @Override
    public BlockState getState() {
        return CraftBlockStates.create(this);
    }

    /** Block entity at this block, null if there is none */
    public BlockEntity getBlockEntity() {
        return world.getBlockEntity(position);
    }

    @Override
    public boolean isBlockPowered() {
        return world.getDirectSignalTo(position) > 0;
    }

    @Override
    public boolean isBlockIndirectlyPowered() {
        return world.hasNeighborSignal(position);
    }

    /** Highest power supplied by the neighbours, also counting the power level of redstone wire next to it */
    public int getBlockPower() {
        int power = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = position.relative(direction);
            power = Math.max(power, world.getSignal(neighbor, direction));
            net.minecraft.world.level.block.state.BlockState state = world.getBlockState(neighbor);
            if (state.is(Blocks.REDSTONE_WIRE)) {
                power = Math.max(power, state.getValue(RedstoneWireBlock.POWER));
            }
        }
        return power;
    }

    @Override
    public boolean isEmpty() {
        return getBlockState().isAir();
    }

    @Override
    public Object getMetadataKey() {
        return new GlobalPos(world.dimension(), position);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftBlock other && other.world == world && other.position.equals(position);
    }

    @Override
    public int hashCode() {
        return position.hashCode() ^ world.hashCode();
    }

    @Override
    public String toString() {
        return "CraftBlock{world=" + world.dimension().identifier() + ", x=" + getX() + ", y=" + getY() + ", z=" + getZ() + ", type=" + getType() + "}";
    }

    public static Direction blockFaceToNotch(BlockFace face) {
        return switch (face) {
            case DOWN -> Direction.DOWN;
            case UP -> Direction.UP;
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case EAST -> Direction.EAST;
            default -> null;
        };
    }

    public static BlockFace notchToBlockFace(Direction direction) {
        if (direction == null) {
            return BlockFace.SELF;
        }
        return switch (direction) {
            case DOWN -> BlockFace.DOWN;
            case UP -> BlockFace.UP;
            case NORTH -> BlockFace.NORTH;
            case SOUTH -> BlockFace.SOUTH;
            case WEST -> BlockFace.WEST;
            case EAST -> BlockFace.EAST;
        };
    }
}
