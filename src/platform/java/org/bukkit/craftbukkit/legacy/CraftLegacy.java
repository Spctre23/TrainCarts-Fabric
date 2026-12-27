package org.bukkit.craftbukkit.legacy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import com.mojang.serialization.Dynamic;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Material;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;

/**
 * Translates between modern materials and the numerical id's with data values used before Minecraft 1.13.
 * The block states come from the tables of the Minecraft data converter, the names of items
 * from the material table of BKCommonLib.
 */
public final class CraftLegacy {
    /** Data version of Minecraft 1.13, the version of which the data converter outputs block states */
    private static final int VERSION_1_13 = 1519;

    private static final Map<Material, Material> LEGACY_TO_MODERN = new EnumMap<>(Material.class);
    private static final Map<Material, Material> MODERN_TO_LEGACY = new EnumMap<>(Material.class);
    private static final Map<Integer, BlockState> LEGACY_TO_STATE = new HashMap<>();
    private static final Map<BlockState, MaterialData> stateToMaterial = new IdentityHashMap<>();
    /** Legacy data of the states of blocks of which not all states existed back then */
    private static final Map<Block, MaterialData> BLOCK_TO_MATERIAL = new HashMap<>();

    static {
        loadNames();
        loadStates();
    }

    private CraftLegacy() {
    }

    private static void loadNames() {
        String path = "/com/bergerkiller/bukkit/common/internal/resources/mat_to_legacy.txt";
        try (InputStream stream = CraftLegacy.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing resource " + path);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            for (String line; (line = reader.readLine()) != null;) {
                int index = line.indexOf('=');
                if (index == -1) {
                    continue;
                }
                Material modern = Material.getMaterial(line.substring(0, index).trim());
                Material legacy = Material.getMaterial("LEGACY_" + line.substring(index + 1).trim());
                if (modern != null && legacy != null) {
                    MODERN_TO_LEGACY.putIfAbsent(modern, legacy);
                    LEGACY_TO_MODERN.putIfAbsent(legacy, modern);
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void loadStates() {
        int targetVersion = CraftMagicNumbers.INSTANCE.getDataVersion();
        for (Material legacy : Material.values()) {
            if (!legacy.isLegacy() || legacy.getId() >= 256) {
                continue;
            }
            // Data 0 comes last in the per-block mapping lookup, so that it is the preferred one
            for (int data = 0; data < 16; data++) {
                Dynamic<?> old = BlockStateData.getTag(legacy.getId() << 4 | data);
                if (old == null) {
                    continue;
                }
                Dynamic<?> tag = DataFixers.getDataFixer().update(References.BLOCK_STATE, old.convert(NbtOps.INSTANCE), VERSION_1_13, targetVersion);
                if (!(tag.getValue() instanceof CompoundTag compound)) {
                    continue;
                }
                BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK, compound);
                if (state.isAir() && legacy != Material.LEGACY_AIR) {
                    continue;
                }
                LEGACY_TO_STATE.put(legacy.getId() << 4 | data, state);
                MaterialData materialData = legacy.getNewData((byte) data);
                stateToMaterial.putIfAbsent(state, materialData);
                BLOCK_TO_MATERIAL.putIfAbsent(state.getBlock(), materialData);

                Material modern = CraftMagicNumbers.getMaterial(state.getBlock());
                MODERN_TO_LEGACY.putIfAbsent(modern, legacy);
                if (data == 0) {
                    LEGACY_TO_MODERN.putIfAbsent(legacy, modern);
                }
            }
        }
    }

    /** Modern material of a legacy one. Returns the input when already modern. */
    public static Material fromLegacy(Material material) {
        if (material == null || !material.isLegacy()) {
            return material;
        }
        return LEGACY_TO_MODERN.getOrDefault(material, Material.AIR);
    }

    public static Material fromLegacy(MaterialData data) {
        Material type = data.getItemType();
        if (type.isLegacy() && type.getId() < 256) {
            BlockState state = LEGACY_TO_STATE.get(type.getId() << 4 | (data.getData() & 0xF));
            if (state != null) {
                return CraftMagicNumbers.getMaterial(state.getBlock());
            }
        }
        return fromLegacy(type);
    }

    /** Legacy material of a modern one, LEGACY_AIR if it did not exist yet. Returns the input when already legacy. */
    public static Material toLegacy(Material material) {
        if (material == null || material.isLegacy()) {
            return material;
        }
        return MODERN_TO_LEGACY.getOrDefault(material, Material.LEGACY_AIR);
    }

    public static byte toLegacyData(BlockState state) {
        MaterialData data = stateToMaterial.get(state);
        if (data == null) {
            data = BLOCK_TO_MATERIAL.get(state.getBlock());
        }
        return data == null ? 0 : data.getData();
    }

    public static BlockState fromLegacyData(Material material, byte data) {
        Material legacy = toLegacy(material);
        BlockState state = null;
        if (legacy.getId() < 256) {
            state = LEGACY_TO_STATE.get(legacy.getId() << 4 | (data & 0xF));
            if (state == null) {
                state = LEGACY_TO_STATE.get(legacy.getId() << 4);
            }
        }
        if (state == null) {
            Block block = CraftMagicNumbers.getBlock(fromLegacy(material));
            state = (block == null ? net.minecraft.world.level.block.Blocks.AIR : block).defaultBlockState();
        }
        return state;
    }

    /** Material and data of a block state */
    public static MaterialData toMaterialData(BlockState state) {
        MaterialData data = stateToMaterial.get(state);
        return data == null ? toLegacy(CraftMagicNumbers.getMaterial(state.getBlock())).getNewData(toLegacyData(state)) : data.clone();
    }
}
