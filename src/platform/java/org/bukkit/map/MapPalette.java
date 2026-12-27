package org.bukkit.map;

import java.awt.Color;

import net.minecraft.world.level.material.MapColor;

/** Colors that can be displayed on a map */
public final class MapPalette {
    private MapPalette() {
    }

    public static Color getColor(byte index) {
        int argb = MapColor.getColorFromPackedId(index & 0xFF);
        return new Color(argb, true);
    }

    /** Index of the color that looks most like the given color */
    public static byte matchColor(int r, int g, int b) {
        int best = 0;
        long bestDistance = Long.MAX_VALUE;
        for (int index = 4; index < 256; index++) {
            Color color = getColor((byte) index);
            if (color.getAlpha() == 0) {
                continue;
            }
            // Weighted by how the human eye perceives colors
            long meanRed = (r + color.getRed()) / 2;
            long dr = r - color.getRed(), dg = g - color.getGreen(), db = b - color.getBlue();
            long distance = (512 + meanRed) * dr * dr + 1024 * dg * dg + (767 - meanRed) * db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = index;
            }
        }
        return (byte) best;
    }
}
