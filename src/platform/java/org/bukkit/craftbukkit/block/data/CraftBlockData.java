package org.bukkit.craftbukkit.block.data;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;

public class CraftBlockData implements BlockData {
    private final BlockState state;

    protected CraftBlockData(BlockState state) {
        this.state = state;
    }

    public BlockState getState() {
        return state;
    }

    /** Parses the text representation, such as minecraft:rail[shape=north_south] */
    public static CraftBlockData fromString(String text) {
        try {
            return fromData(net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK, text, false).blockState());
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalArgumentException("Not a valid block: " + text, e);
        }
    }

    public static CraftBlockData fromData(BlockState state) {
        return new CraftBlockData(state);
    }

    @Override
    public Material getMaterial() {
        return CraftMagicNumbers.getMaterial(state.getBlock());
    }

    @Override
    public String getAsString() {
        return BlockStateParser.serialize(state);
    }

    @Override
    public BlockData clone() {
        return this; // immutable
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftBlockData other && other.state == state;
    }

    @Override
    public int hashCode() {
        return state.hashCode();
    }

    @Override
    public String toString() {
        return "CraftBlockData{" + getAsString() + "}";
    }
}
