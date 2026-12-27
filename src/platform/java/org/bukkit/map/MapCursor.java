package org.bukkit.map;

import java.util.Locale;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;

/** Marker displayed on a map */
public final class MapCursor {
    private final byte x;
    private final byte y;
    private final byte direction;
    private final Type type;
    private final boolean visible;
    private final String caption;

    public MapCursor(byte x, byte y, byte direction, Type type, boolean visible) {
        this(x, y, direction, type, visible, (String) null);
    }

    public MapCursor(byte x, byte y, byte direction, Type type, boolean visible, String caption) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.type = type;
        this.visible = visible;
        this.caption = caption;
    }

    public byte getX() {
        return x;
    }

    public byte getY() {
        return y;
    }

    public byte getDirection() {
        return direction;
    }

    public Type getType() {
        return type;
    }

    public boolean isVisible() {
        return visible;
    }

    public String getCaption() {
        return caption;
    }

    /** Has the same order as the map_decoration_type registry of Minecraft */
    public enum Type implements Keyed {
        PLAYER, FRAME, RED_MARKER, BLUE_MARKER, TARGET_X, TARGET_POINT, PLAYER_OFF_MAP, PLAYER_OFF_LIMITS, MANSION,
        MONUMENT, BANNER_WHITE, BANNER_ORANGE, BANNER_MAGENTA, BANNER_LIGHT_BLUE, BANNER_YELLOW, BANNER_LIME, BANNER_PINK,
        BANNER_GRAY, BANNER_LIGHT_GRAY, BANNER_CYAN, BANNER_PURPLE, BANNER_BLUE, BANNER_BROWN, BANNER_GREEN, BANNER_RED,
        BANNER_BLACK, RED_X, VILLAGE_DESERT, VILLAGE_PLAINS, VILLAGE_SAVANNA, VILLAGE_SNOWY, VILLAGE_TAIGA, JUNGLE_TEMPLE,
        SWAMP_HUT, TRIAL_CHAMBERS, ABANDONED_CAMP, ANCIENT_CITY, DESERT_PYRAMID, MINESHAFT, OCEAN_RUIN_WARM;

        @Override
        public NamespacedKey getKey() {
            return NamespacedKey.minecraft(name().toLowerCase(Locale.ROOT));
        }

        public byte getValue() {
            return (byte) ordinal();
        }
    }
}
