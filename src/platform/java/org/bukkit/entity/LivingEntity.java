package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.projectiles.ProjectileSource;

public interface LivingEntity extends Entity, ProjectileSource {
    void damage(double amount);

    void damage(double amount, Entity source);

    double getHealth();

    void setHealth(double health);

    double getEyeHeight();

    double getEyeHeight(boolean ignorePose);

    Location getEyeLocation();

    EntityEquipment getEquipment();

    boolean canUseEquipmentSlot(EquipmentSlot slot);

    boolean isGliding();

    void setGliding(boolean gliding);

    boolean isCollidable();

    boolean hasLineOfSight(Entity other);
}
