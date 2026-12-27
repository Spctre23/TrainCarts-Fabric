package org.bukkit.craftbukkit;

import net.minecraft.world.level.block.Block;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.legacy.CraftLegacy;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;

public final class CraftEffect {

    private CraftEffect() {
    }

    /** Turns the data of an effect into the number used by the level event packet */
    public static int getDataValue(Effect effect, Object data) {
        if (data instanceof Number number) {
            return number.intValue();
        } else if (data instanceof BlockData blockData) {
            return Block.getId(((CraftBlockData) blockData).getState());
        } else if (data instanceof MaterialData materialData) {
            return Block.getId(CraftLegacy.fromLegacyData(materialData.getItemType(), materialData.getData()));
        } else if (data instanceof Material material) {
            if (effect == Effect.RECORD_PLAY) {
                return net.minecraft.world.item.Item.getId(CraftMagicNumbers.getItem(material));
            }
            return Block.getId(CraftMagicNumbers.getBlock(material).defaultBlockState());
        } else if (data instanceof BlockFace face) {
            return CraftBlock.blockFaceToNotch(face).get3DDataValue();
        }
        return 0;
    }
}
