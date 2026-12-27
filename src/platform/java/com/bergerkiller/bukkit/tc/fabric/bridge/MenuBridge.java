package com.bergerkiller.bukkit.tc.fabric.bridge;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.bukkit.inventory.InventoryView;

/** Implemented by all container menus. The names without a prefix are those of CraftBukkit, as used by BKCommonLib. */
public interface MenuBridge {
    /** View of the menu, null if the menu is not opened by a player yet */
    InventoryView getBukkitView();

    void traincarts$setPlayer(Player player);

    void setTitle(Component title);

    /** Whether the menu is closed when the player gets too far away from the block */
    boolean traincarts$checksReachable();
}
