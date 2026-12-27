package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.MenuBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.inventory.InventoryView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin implements MenuBridge {
    /** Name is that of CraftBukkit, as used by BKCommonLib */
    public boolean checkReachable = true;
    @Unique
    private Player traincarts$player;
    @Unique
    private Component traincarts$title;
    @Unique
    private CraftInventoryView traincarts$view;

    @Override
    public InventoryView getBukkitView() {
        if (traincarts$view == null && traincarts$player != null && Bukkit.getServer() != null) {
            traincarts$view = new CraftInventoryView((AbstractContainerMenu) (Object) this, traincarts$player, null);
            if (traincarts$title != null) {
                traincarts$view.setTitle(traincarts$title);
            }
        }
        return traincarts$view;
    }

    @Override
    public boolean traincarts$checksReachable() {
        return checkReachable;
    }

    @Override
    public void traincarts$setPlayer(Player player) {
        traincarts$player = player;
    }

    @Override
    public void setTitle(Component title) {
        traincarts$title = title;
        if (traincarts$view != null) {
            traincarts$view.setTitle(title);
        }
    }
}
