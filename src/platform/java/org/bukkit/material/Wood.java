package org.bukkit.material;

import org.bukkit.Material;
import org.bukkit.TreeSpecies;

public class Wood extends MaterialData {
    public Wood() {
        this(Material.LEGACY_WOOD, (byte) 0);
    }

    public Wood(Material type, byte data) {
        super(type, data);
    }

    /** Whether this is the second block type (LOG_2, LEAVES_2), which stores the acacia and dark oak species */
    private boolean isSecondType() {
        return getItemType() == Material.LEGACY_LOG_2 || getItemType() == Material.LEGACY_LEAVES_2;
    }

    /** Bits of the metadata that store the species */
    int getSpeciesMask() {
        return 0x7;
    }

    public TreeSpecies getSpecies() {
        return TreeSpecies.getByData((byte) ((getData() & getSpeciesMask()) + (isSecondType() ? 4 : 0)));
    }

    public void setSpecies(TreeSpecies species) {
        int data = species.getData() - (isSecondType() ? 4 : 0);
        if (data < 0 || data > getSpeciesMask()) {
            throw new IllegalArgumentException("Invalid tree species for block type " + getItemType() + ": " + species);
        }
        setData((byte) ((getData() & ~getSpeciesMask()) | data));
    }

    @Override
    public Wood clone() {
        return (Wood) super.clone();
    }
}
