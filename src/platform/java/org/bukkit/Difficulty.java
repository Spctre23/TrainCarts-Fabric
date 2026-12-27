package org.bukkit;

public enum Difficulty {
    PEACEFUL, EASY, NORMAL, HARD;

    public int getValue() {
        return ordinal();
    }

    public static Difficulty getByValue(int value) {
        return value >= 0 && value < values().length ? values()[value] : null;
    }
}
