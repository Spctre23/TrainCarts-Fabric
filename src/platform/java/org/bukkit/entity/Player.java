package org.bukkit.entity;

import java.util.Set;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public interface Player extends HumanEntity, OfflinePlayer {
    String getDisplayName();

    String getPlayerListName();

    boolean isSneaking();

    void setSneaking(boolean sneak);

    boolean isSprinting();

    void setSprinting(boolean sprinting);

    boolean getAllowFlight();

    void setAllowFlight(boolean flight);

    boolean isFlying();

    void setFlying(boolean value);

    float getFlySpeed();

    float getWalkSpeed();

    boolean canSee(Player player);

    boolean canSee(Entity entity);

    void updateInventory();

    boolean performCommand(String command);

    void playSound(Location location, Sound sound, float volume, float pitch);

    void playEffect(Location loc, Effect effect, int data);

    void sendSignChange(Location loc, String[] lines);

    void sendEquipmentChange(LivingEntity entity, EquipmentSlot slot, ItemStack item);

    void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut);

    /** Channels that the client declared it can receive custom payloads on */
    Set<String> getListeningPluginChannels();

    void sendPluginMessage(Plugin source, String channel, byte[] message);

    /** Gets the experience level */
    int getLevel();
}
