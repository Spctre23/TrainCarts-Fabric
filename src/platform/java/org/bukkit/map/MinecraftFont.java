package org.bukkit.map;

/** Font with 8 pixels high characters. Contains the printable ASCII characters. */
public class MinecraftFont extends MapFont {
    /**
     * All characters from space to tilde, as hexadecimal numbers separated by a space. Every two digits store
     * a column of pixels, of which the lowest bit is the topmost pixel.
     */
    private static final String GLYPHS = "000000 5F 070007 147F147F14 242A7F2A12 2313086462 3649562050 07 "
            + "1C2241 41221C 2A1C7F1C2A 08083E0808 8060 0808080808 60 2010080402 "
            + "3E5149453E 427F40 7249494946 2141494D33 1814127F10 2745454539 3C4A494931 4121110907 "
            + "3649494936 464949291E 24 8064 08142241 1414141414 41221408 0201590906 "
            + "3E415D594E 7C1211127C 7F49494936 3E41414122 7F4141413E 7F49494941 7F09090901 3E41415173 "
            + "7F0808087F 417F41 204040403F 7F08142241 7F40404040 7F021C027F 7F0408107F 3E4141413E "
            + "7F09090906 3E4151215E 7F09192946 2649494932 01017F0101 3F4040403F 1F2040201F 3F4038403F "
            + "6314081463 0304780403 6159494D43 7F4141 0204081020 41417F 0402010204 4040404040 "
            + "0102 2054545478 7F48444438 3844444428 384444487F 3854545418 047E0505 18A4A4A47C "
            + "7F08040478 7D 408080807D 7F102844 3F40 7C04780478 7C04040478 3844444438 "
            + "FC24242418 18242424FC 7C08040408 4854545424 043F44 3C4040407C 1C2040201C 3C4030403C "
            + "4428102844 1CA0A0A07C 4464544C44 083641 7F 413608 0201020402 ";

    public static final MinecraftFont Font = new MinecraftFont();

    public MinecraftFont() {
        String[] glyphs = GLYPHS.split(" ");
        for (int i = 0; i < glyphs.length; i++) {
            String glyph = glyphs[i];
            int width = glyph.length() / 2;
            boolean[] data = new boolean[width * 8];
            for (int x = 0; x < width; x++) {
                int column = Integer.parseInt(glyph.substring(2 * x, 2 * x + 2), 16);
                for (int y = 0; y < 8; y++) {
                    data[y * width + x] = (column & (1 << y)) != 0;
                }
            }
            setChar((char) (' ' + i), new CharacterSprite(width, 8, data));
        }
    }
}
