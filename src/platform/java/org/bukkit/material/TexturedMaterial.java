package org.bukkit.material;

import org.bukkit.Material;
import java.util.List;

/** Block of which the metadata stores the material the block looks like */
public abstract class TexturedMaterial extends MaterialData {
    protected TexturedMaterial(Material type, byte data) {
        super(type, data);
    }

    public abstract List<Material> getTextures();

    protected int getTextureMask() {
        return 0xF;
    }

    public Material getMaterial() {
        int index = getData() & getTextureMask();
        return getTextures().get(index < getTextures().size() ? index : 0);
    }

    public void setMaterial(Material material) {
        int index = Math.max(0, getTextures().indexOf(material));
        setData((byte) ((getData() & ~getTextureMask()) | index));
    }

    @Override
    public TexturedMaterial clone() {
        return (TexturedMaterial) super.clone();
    }
}
