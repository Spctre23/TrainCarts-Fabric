package org.bukkit.block;

import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;

/** Methods without a side operate on the front of the sign */
public interface Sign extends TileState {
    String[] getLines();

    String getLine(int index);

    void setLine(int index, String line);

    SignSide getSide(Side side);
}
