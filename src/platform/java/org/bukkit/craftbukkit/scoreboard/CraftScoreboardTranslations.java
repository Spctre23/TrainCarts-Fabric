package org.bukkit.craftbukkit.scoreboard;

import java.util.Locale;

import org.bukkit.scoreboard.DisplaySlot;

public final class CraftScoreboardTranslations {
    private static final String TEAM_PREFIX = "sidebar.team.";

    private CraftScoreboardTranslations() {
    }

    public static DisplaySlot toBukkitSlot(net.minecraft.world.scores.DisplaySlot slot) {
        String name = slot.getSerializedName();
        return switch (name) {
            case "list" -> DisplaySlot.PLAYER_LIST;
            case "sidebar" -> DisplaySlot.SIDEBAR;
            case "below_name" -> DisplaySlot.BELOW_NAME;
            default -> DisplaySlot.valueOf("SIDEBAR_" + name.substring(TEAM_PREFIX.length()).toUpperCase(Locale.ROOT));
        };
    }

    public static net.minecraft.world.scores.DisplaySlot fromBukkitSlot(DisplaySlot slot) {
        for (net.minecraft.world.scores.DisplaySlot candidate : net.minecraft.world.scores.DisplaySlot.values()) {
            if (toBukkitSlot(candidate) == slot) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("Unknown display slot " + slot);
    }
}
