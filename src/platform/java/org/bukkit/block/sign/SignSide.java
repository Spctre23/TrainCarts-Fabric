package org.bukkit.block.sign;

public interface SignSide {
    String[] getLines();

    String getLine(int index);

    void setLine(int index, String line);
}
