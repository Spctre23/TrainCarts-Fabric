package org.bukkit.entity;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.metadata.Metadatable;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.util.Vector;

public interface Entity extends Metadatable, CommandSender, PersistentDataHolder {
    Location getLocation();

    Location getLocation(Location loc);

    void setVelocity(Vector velocity);

    Vector getVelocity();

    double getHeight();

    double getWidth();

    boolean isOnGround();

    World getWorld();

    boolean teleport(Location location);

    boolean teleport(Location location, TeleportCause cause);

    boolean teleport(Entity destination);

    List<Entity> getNearbyEntities(double x, double y, double z);

    int getEntityId();

    int getFireTicks();

    int getMaxFireTicks();

    void setFireTicks(int ticks);

    void remove();

    boolean isDead();

    /** Whether the entity is alive and spawned in a world */
    boolean isValid();

    @Override
    Server getServer();

    Entity getPassenger();

    boolean setPassenger(Entity passenger);

    List<Entity> getPassengers();

    boolean addPassenger(Entity passenger);

    boolean removePassenger(Entity passenger);

    boolean isEmpty();

    boolean eject();

    float getFallDistance();

    void setFallDistance(float distance);

    void setLastDamageCause(EntityDamageEvent event);

    EntityDamageEvent getLastDamageCause();

    UUID getUniqueId();

    int getTicksLived();

    void setTicksLived(int value);

    void playEffect(EntityEffect type);

    EntityType getType();

    boolean isInsideVehicle();

    boolean leaveVehicle();

    Entity getVehicle();

    void setCustomName(String name);

    String getCustomName();

    void setCustomNameVisible(boolean flag);

    boolean isCustomNameVisible();

    Set<String> getScoreboardTags();

    boolean addScoreboardTag(String tag);

    boolean removeScoreboardTag(String tag);
}
