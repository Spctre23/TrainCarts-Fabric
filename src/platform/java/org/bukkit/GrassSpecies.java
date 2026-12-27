package org.bukkit;

public enum GrassSpecies {
    DEAD, NORMAL, FERN_LIKE;

    public byte getData() {
        return (byte) ordinal();
    }

    public static GrassSpecies getByData(byte data) {
        return data >= 0 && data < values().length ? values()[data] : null;
    }
}
