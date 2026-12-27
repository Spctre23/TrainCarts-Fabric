package org.bukkit;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Immutable ARGB color */
@SerializableAs("Color")
public final class Color implements ConfigurationSerializable {
    public static final Color WHITE = fromRGB(0xFFFFFF);
    public static final Color SILVER = fromRGB(0xC0C0C0);
    public static final Color GRAY = fromRGB(0x808080);
    public static final Color BLACK = fromRGB(0x000000);
    public static final Color RED = fromRGB(0xFF0000);
    public static final Color MAROON = fromRGB(0x800000);
    public static final Color YELLOW = fromRGB(0xFFFF00);
    public static final Color OLIVE = fromRGB(0x808000);
    public static final Color LIME = fromRGB(0x00FF00);
    public static final Color GREEN = fromRGB(0x008000);
    public static final Color AQUA = fromRGB(0x00FFFF);
    public static final Color TEAL = fromRGB(0x008080);
    public static final Color BLUE = fromRGB(0x0000FF);
    public static final Color NAVY = fromRGB(0x000080);
    public static final Color FUCHSIA = fromRGB(0xFF00FF);
    public static final Color PURPLE = fromRGB(0x800080);
    public static final Color ORANGE = fromRGB(0xFFA500);

    private final int argb;

    private Color(int argb) {
        this.argb = argb;
    }

    private static int component(int value, String name) {
        if (value < 0 || value > 255) {
            throw new IllegalArgumentException(name + "[" + value + "] is not between 0-255");
        }
        return value;
    }

    public static Color fromARGB(int alpha, int red, int green, int blue) {
        return new Color(component(alpha, "Alpha") << 24 | component(red, "Red") << 16
                | component(green, "Green") << 8 | component(blue, "Blue"));
    }

    public static Color fromARGB(int argb) {
        return new Color(argb);
    }

    public static Color fromRGB(int red, int green, int blue) {
        return fromARGB(255, red, green, blue);
    }

    public static Color fromRGB(int rgb) {
        if ((rgb >> 24) != 0) {
            throw new IllegalArgumentException("Extraneous data in: " + rgb);
        }
        return new Color(0xFF000000 | rgb);
    }

    public int getAlpha() {
        return argb >>> 24;
    }

    public int getRed() {
        return (argb >> 16) & 0xFF;
    }

    public int getGreen() {
        return (argb >> 8) & 0xFF;
    }

    public int getBlue() {
        return argb & 0xFF;
    }

    public int asRGB() {
        return argb & 0xFFFFFF;
    }

    public int asARGB() {
        return argb;
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ALPHA", getAlpha());
        result.put("RED", getRed());
        result.put("BLUE", getBlue());
        result.put("GREEN", getGreen());
        return result;
    }

    public static Color deserialize(Map<String, Object> map) {
        return fromARGB(map.containsKey("ALPHA") ? asInt(map, "ALPHA") : 255, asInt(map, "RED"), asInt(map, "GREEN"), asInt(map, "BLUE"));
    }

    private static int asInt(Map<String, Object> map, String key) {
        if (!(map.get(key) instanceof Number number)) {
            throw new IllegalArgumentException(key + " not in map " + map);
        }
        return number.intValue();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Color other && other.argb == argb;
    }

    @Override
    public int hashCode() {
        return argb ^ Color.class.hashCode();
    }

    @Override
    public String toString() {
        return "Color:[argb0x" + String.format("%08X", argb) + "]";
    }
}
