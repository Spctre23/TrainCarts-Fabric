package org.bukkit.material;

import java.util.List;

import org.bukkit.Material;

public class Step extends TexturedMaterial {
    public Step() {
        this(Material.LEGACY_STEP, (byte) 0);
    }

    public Step(Material type, byte data) {
        super(type, data);
    }

    @Override
    public List<Material> getTextures() {
        return List.of(Material.LEGACY_STONE, Material.LEGACY_SANDSTONE, Material.LEGACY_WOOD, Material.LEGACY_COBBLESTONE, Material.LEGACY_BRICK, Material.LEGACY_SMOOTH_BRICK, Material.LEGACY_NETHER_BRICK, Material.LEGACY_QUARTZ_BLOCK);
    }

    @Override
    protected int getTextureMask() {
        return 0x7;
    }

    @Override
    public Step clone() {
        return (Step) super.clone();
    }
}
