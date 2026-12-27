package org.bukkit.craftbukkit.util;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import org.bukkit.Material;
import org.bukkit.craftbukkit.legacy.CraftLegacy;

/** Maps between the Material enum and the blocks and items of Minecraft */
public final class CraftMagicNumbers {
    public static final CraftMagicNumbers INSTANCE = new CraftMagicNumbers();

    private static final Map<Block, Material> BLOCK_MATERIAL = new IdentityHashMap<>();
    private static final Map<Item, Material> ITEM_MATERIAL = new IdentityHashMap<>();
    private static final Map<Material, Block> MATERIAL_BLOCK = new HashMap<>();
    private static final Map<Material, Item> MATERIAL_ITEM = new HashMap<>();

    static {
        for (Material material : Material.values()) {
            if (material.isLegacy()) {
                continue;
            }
            Identifier key = CraftNamespacedKey.toMinecraft(material.getKey());
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(block -> {
                BLOCK_MATERIAL.put(block, material);
                MATERIAL_BLOCK.put(material, block);
            });
            BuiltInRegistries.ITEM.getOptional(key).ifPresent(item -> {
                ITEM_MATERIAL.put(item, material);
                MATERIAL_ITEM.put(material, item);
            });
        }
    }

    private CraftMagicNumbers() {
    }

    public int getDataVersion() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }

    /** Material of a block. Blocks added by other mods have no material of their own, and are represented by a similar one. */
    public static Material getMaterial(Block block) {
        Material material = BLOCK_MATERIAL.get(block);
        if (material != null) {
            return material;
        }
        if (block instanceof BaseRailBlock rail) {
            return rail.isStraight() ? Material.ACTIVATOR_RAIL : Material.RAIL;
        }
        return Material.STONE;
    }

    /** Material of an item. Items added by other mods have no material of their own, and are represented by paper. */
    public static Material getMaterial(Item item) {
        return ITEM_MATERIAL.getOrDefault(item, Material.PAPER);
    }

    public static Item getItem(Material material) {
        return MATERIAL_ITEM.get(modern(material));
    }

    public static Block getBlock(Material material) {
        return MATERIAL_BLOCK.get(modern(material));
    }

    private static Material modern(Material material) {
        return material != null && material.isLegacy() ? CraftLegacy.fromLegacy(material) : material;
    }

    public static boolean isSolid(Material material) {
        Block block = getBlock(material);
        return block != null && block.defaultBlockState().isSolid();
    }

    public static int getMaxStackSize(Material material) {
        Item item = getItem(material);
        return item == null ? 64 : item.components().getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }

    public static int getMaxDurability(Material material) {
        Item item = getItem(material);
        return item == null ? 0 : item.components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
    }
}
