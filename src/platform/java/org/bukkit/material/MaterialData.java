package org.bukkit.material;

import org.bukkit.Material;

/** Pre-flattening (Minecraft 1.12) block or item type and its numerical metadata */
public class MaterialData implements Cloneable {
    private final Material type;
    private byte data;

    public MaterialData(Material type) {
        this(type, (byte) 0);
    }

    public MaterialData(Material type, byte data) {
        this.type = type;
        this.data = data;
    }

    public byte getData() {
        return data;
    }

    public void setData(byte data) {
        this.data = data;
    }

    protected final boolean hasBit(int bit) {
        return (data & bit) != 0;
    }

    protected final void setBit(int bit, boolean set) {
        data = (byte) (set ? (data | bit) : (data & ~bit));
    }

    public Material getItemType() {
        return type;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + type + "](" + data + ")";
    }

    @Override
    public int hashCode() {
        return (type.hashCode() << 8) ^ data;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof MaterialData other && other.type == type && other.data == data;
    }

    @Override
    public MaterialData clone() {
        try {
            return (MaterialData) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
