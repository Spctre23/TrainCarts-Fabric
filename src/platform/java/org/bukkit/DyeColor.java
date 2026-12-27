package org.bukkit;

public enum DyeColor {
    WHITE(0xF9FFFE), ORANGE(0xF9801D), MAGENTA(0xC74EBD), LIGHT_BLUE(0x3AB3DA), YELLOW(0xFED83D), LIME(0x80C71F),
    PINK(0xF38BAA), GRAY(0x474F52), LIGHT_GRAY(0x9D9D97), CYAN(0x169C9C), PURPLE(0x8932B8), BLUE(0x3C44AA),
    BROWN(0x835432), GREEN(0x5E7C16), RED(0xB02E26), BLACK(0x1D1D21);

    private final Color color;

    DyeColor(int rgb) {
        this.color = Color.fromRGB(rgb);
    }

    public Color getColor() {
        return color;
    }

    public byte getWoolData() {
        return (byte) ordinal();
    }

    public byte getDyeData() {
        return (byte) (15 - ordinal());
    }

    public static DyeColor getByWoolData(byte data) {
        return data >= 0 && data < 16 ? values()[data] : null;
    }
}
