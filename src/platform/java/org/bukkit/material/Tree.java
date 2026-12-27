package org.bukkit.material;

import org.bukkit.Material;

public class Tree extends Wood {
    public Tree() {
        this(Material.LEGACY_LOG, (byte) 0);
    }

    public Tree(Material type, byte data) {
        super(type, data);
    }

    @Override
    int getSpeciesMask() {
        return 0x3;
    }

    @Override
    public Tree clone() {
        return (Tree) super.clone();
    }
}
