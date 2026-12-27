package org.bukkit.craftbukkit.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.bukkit.ChatColor;

/** Converts between text with section-sign formatting codes and chat components */
public final class CraftChatMessage {

    private CraftChatMessage() {
    }

    /** Exposes the formatting codes. BKCommonLib refers to this by name. */
    public static final class StringMessage {
        private static final Map<Character, ChatFormatting> formatMap;

        static {
            Map<Character, ChatFormatting> formats = new HashMap<>();
            for (ChatFormatting format : ChatFormatting.values()) {
                formats.put(format.toString().charAt(1), format);
            }
            formatMap = Collections.unmodifiableMap(formats);
        }

        private StringMessage() {
        }
    }

    public static ChatColor getColor(ChatFormatting format) {
        return ChatColor.getByChar(format.toString().charAt(1));
    }

    public static ChatFormatting getColor(ChatColor color) {
        return ChatFormatting.getByCode(color.getChar());
    }

    public static Component[] fromString(String message) {
        return fromString(message, false);
    }

    /** Parses text into one component, or one component for every line when newlines are not kept */
    public static Component[] fromString(String message, boolean keepNewlines) {
        if (message == null || message.isEmpty()) {
            return new Component[] { Component.empty() };
        }
        List<Component> lines = new ArrayList<>();
        MutableComponent line = Component.empty();
        StringBuilder text = new StringBuilder();
        Style style = Style.EMPTY;
        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            if (c == '\n' && !keepNewlines) {
                append(line, text, style);
                lines.add(simplify(line));
                line = Component.empty();
                continue;
            }
            if (c != ChatColor.COLOR_CHAR || i + 1 >= message.length()) {
                text.append(c);
                continue;
            }
            char code = Character.toLowerCase(message.charAt(i + 1));
            if (code == 'x') {
                Integer rgb = parseHex(message, i + 2);
                if (rgb != null) {
                    append(line, text, style);
                    style = Style.EMPTY.withColor(TextColor.fromRgb(rgb));
                    i += 13;
                    continue;
                }
            }
            ChatFormatting format = ChatFormatting.getByCode(code);
            if (format == null) {
                text.append(c);
                continue;
            }
            append(line, text, style);
            style = format == ChatFormatting.RESET ? Style.EMPTY : style.applyLegacyFormat(format);
            i++;
        }
        append(line, text, style);
        lines.add(simplify(line));
        return lines.toArray(new Component[0]);
    }

    private static Integer parseHex(String message, int start) {
        if (start + 12 > message.length()) {
            return null;
        }
        int rgb = 0;
        for (int i = start; i < start + 12; i += 2) {
            int digit = Character.digit(message.charAt(i + 1), 16);
            if (message.charAt(i) != ChatColor.COLOR_CHAR || digit == -1) {
                return null;
            }
            rgb = rgb << 4 | digit;
        }
        return rgb;
    }

    private static void append(MutableComponent line, StringBuilder text, Style style) {
        if (!text.isEmpty()) {
            line.append(Component.literal(text.toString()).setStyle(style));
            text.setLength(0);
        }
    }

    private static Component simplify(MutableComponent line) {
        return line.getSiblings().size() == 1 ? line.getSiblings().get(0) : line;
    }

    public static Component fromStringOrEmpty(String message) {
        return fromString(message, true)[0];
    }

    public static Component fromStringOrNull(String message) {
        return message == null || message.isEmpty() ? null : fromStringOrEmpty(message);
    }

    /** Turns a component into text with formatting codes */
    public static String fromComponent(Component component) {
        if (component == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        Style[] last = { Style.EMPTY };
        component.visit((style, text) -> {
            if (!text.isEmpty()) {
                if (!sameFormat(last[0], style)) {
                    String codes = codes(style);
                    if (!codes.startsWith("\u00A7") || style.getColor() == null) {
                        if (!last[0].isEmpty()) {
                            result.append(ChatColor.RESET);
                        }
                    }
                    result.append(codes);
                    last[0] = style;
                }
                result.append(text);
            }
            return Optional.empty();
        }, Style.EMPTY);
        return result.toString();
    }

    private static boolean sameFormat(Style a, Style b) {
        return java.util.Objects.equals(a.getColor(), b.getColor()) && a.isBold() == b.isBold() && a.isItalic() == b.isItalic()
                && a.isObfuscated() == b.isObfuscated() && a.isStrikethrough() == b.isStrikethrough() && a.isUnderlined() == b.isUnderlined();
    }

    private static String codes(Style style) {
        StringBuilder codes = new StringBuilder();
        TextColor color = style.getColor();
        if (color != null) {
            ChatColor named = named(color);
            if (named != null) {
                codes.append(named);
            } else {
                codes.append("\u00A7x");
                for (char digit : String.format("%06x", color.getValue()).toCharArray()) {
                    codes.append(ChatColor.COLOR_CHAR).append(digit);
                }
            }
        }
        if (style.isObfuscated()) {
            codes.append(ChatColor.MAGIC);
        }
        if (style.isBold()) {
            codes.append(ChatColor.BOLD);
        }
        if (style.isStrikethrough()) {
            codes.append(ChatColor.STRIKETHROUGH);
        }
        if (style.isUnderlined()) {
            codes.append(ChatColor.UNDERLINE);
        }
        if (style.isItalic()) {
            codes.append(ChatColor.ITALIC);
        }
        return codes.toString();
    }

    private static ChatColor named(TextColor color) {
        String name = color.serialize();
        if (name.startsWith("#")) {
            return null;
        }
        try {
            return ChatColor.valueOf(name.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
