package org.bukkit;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Legacy section-sign chat colors and formats */
public enum ChatColor {
    BLACK('0'), DARK_BLUE('1'), DARK_GREEN('2'), DARK_AQUA('3'), DARK_RED('4'), DARK_PURPLE('5'), GOLD('6'), GRAY('7'),
    DARK_GRAY('8'), BLUE('9'), GREEN('a'), AQUA('b'), RED('c'), LIGHT_PURPLE('d'), YELLOW('e'), WHITE('f'),
    MAGIC('k', true), BOLD('l', true), STRIKETHROUGH('m', true), UNDERLINE('n', true), ITALIC('o', true), RESET('r');

    public static final char COLOR_CHAR = '\u00A7';
    private static final Pattern STRIP_PATTERN = Pattern.compile("(?i)" + COLOR_CHAR + "[0-9A-FK-ORX]");
    private static final Map<Character, ChatColor> BY_CHAR = new HashMap<>();
    static {
        for (ChatColor color : values()) {
            BY_CHAR.put(color.code, color);
        }
    }

    private final char code;
    private final boolean format;
    private final String string;

    ChatColor(char code) {
        this(code, false);
    }

    ChatColor(char code, boolean format) {
        this.code = code;
        this.format = format;
        this.string = new String(new char[] {'\u00A7', code});
    }

    public char getChar() {
        return code;
    }

    public boolean isFormat() {
        return format;
    }

    public boolean isColor() {
        return !format && this != RESET;
    }

    @Override
    public String toString() {
        return string;
    }

    public static ChatColor getByChar(char code) {
        return BY_CHAR.get(code);
    }

    public static ChatColor getByChar(String code) {
        return code.isEmpty() ? null : BY_CHAR.get(code.charAt(0));
    }

    public static String stripColor(String input) {
        return input == null ? null : STRIP_PATTERN.matcher(input).replaceAll("");
    }

    public static String translateAlternateColorCodes(char altColorChar, String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == altColorChar && "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx".indexOf(chars[i + 1]) != -1) {
                chars[i] = COLOR_CHAR;
                chars[i + 1] = Character.toLowerCase(chars[i + 1]);
            }
        }
        return new String(chars);
    }
}
