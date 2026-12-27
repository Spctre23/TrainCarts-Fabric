package org.bukkit.material;

import java.util.List;

import org.bukkit.Material;

public class MonsterEggs extends TexturedMaterial {
    public MonsterEggs() {
        this(Material.LEGACY_MONSTER_EGGS, (byte) 0);
    }

    public MonsterEggs(Material type, byte data) {
        super(type, data);
    }

    @Override
    public List<Material> getTextures() {
        return List.of(Material.LEGACY_STONE, Material.LEGACY_COBBLESTONE, Material.LEGACY_SMOOTH_BRICK);
    }

    @Override
    public MonsterEggs clone() {
        return (MonsterEggs) super.clone();
    }
}
