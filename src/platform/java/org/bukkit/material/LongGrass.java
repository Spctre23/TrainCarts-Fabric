package org.bukkit.material;

import org.bukkit.GrassSpecies;
import org.bukkit.Material;

public class LongGrass extends MaterialData {
    public LongGrass() {
        this(Material.LEGACY_LONG_GRASS, (byte) 0);
    }

    public LongGrass(Material type, byte data) {
        super(type, data);
    }

    public GrassSpecies getSpecies() {
        return GrassSpecies.getByData(getData());
    }

    public void setSpecies(GrassSpecies species) {
        setData(species.getData());
    }

    @Override
    public LongGrass clone() {
        return (LongGrass) super.clone();
    }
}
