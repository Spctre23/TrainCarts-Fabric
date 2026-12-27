package org.bukkit.material;

import java.util.List;

import org.bukkit.Material;

public class SmoothBrick extends TexturedMaterial {
    public SmoothBrick() {
        this(Material.LEGACY_SMOOTH_BRICK, (byte) 0);
    }

    public SmoothBrick(Material type, byte data) {
        super(type, data);
    }

    @Override
    public List<Material> getTextures() {
        return List.of(Material.LEGACY_STONE, Material.LEGACY_MOSSY_COBBLESTONE, Material.LEGACY_COBBLESTONE, Material.LEGACY_SMOOTH_BRICK);
    }

    @Override
    public SmoothBrick clone() {
        return (SmoothBrick) super.clone();
    }
}
