package org.bukkit;

public enum TreeSpecies {
    GENERIC, REDWOOD, BIRCH, JUNGLE, ACACIA, DARK_OAK;

    public byte getData() {
        return (byte) ordinal();
    }

    public static TreeSpecies getByData(byte data) {
        return data >= 0 && data < values().length ? values()[data] : null;
    }
}
