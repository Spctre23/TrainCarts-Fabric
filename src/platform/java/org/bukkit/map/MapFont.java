package org.bukkit.map;

import java.util.HashMap;
import java.util.Map;

/** Bitmap font for drawing text on a map */
public class MapFont {
    private final Map<Character, CharacterSprite> chars = new HashMap<>();
    private int height = 0;

    public void setChar(char ch, CharacterSprite sprite) {
        chars.put(ch, sprite);
        height = Math.max(height, sprite.getHeight());
    }

    public CharacterSprite getChar(char ch) {
        return chars.get(ch);
    }

    /** Width of the text in pixels, with one pixel between the characters. Color codes have no width. */
    public int getWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\u00A7') {
                i++;
                continue;
            }
            CharacterSprite sprite = chars.get(ch);
            if (sprite == null) {
                throw new IllegalArgumentException("Text contains invalid characters");
            }
            width += sprite.getWidth() + 1;
        }
        return Math.max(0, width - 1);
    }

    public int getHeight() {
        return height;
    }

    public boolean isValid(String text) {
        return text.chars().allMatch(ch -> ch == '\u00A7' || ch == '\n' || chars.containsKey((char) ch));
    }

    public static class CharacterSprite {
        private final int width;
        private final int height;
        private final boolean[] data;

        public CharacterSprite(int width, int height, boolean[] data) {
            if (data.length != width * height) {
                throw new IllegalArgumentException("size of data does not match dimensions");
            }
            this.width = width;
            this.height = height;
            this.data = data;
        }

        public boolean get(int row, int col) {
            return row >= 0 && col >= 0 && row < height && col < width && data[row * width + col];
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }
    }
}
