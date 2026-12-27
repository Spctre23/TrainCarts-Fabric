package org.bukkit.craftbukkit.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.bergerkiller.bukkit.tc.fabric.bridge.EntityBridge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftPermissions;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.permissions.Permission;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.Vector;

/**
 * Bukkit view of an entity. When an entity is replaced by another instance because it changes
 * dimension or respawns, this object moves along to the new instance.
 */
public class CraftEntity implements Entity {
    protected final CraftServer server;
    // Name of this field is used by BKCommonLib
    protected net.minecraft.world.entity.Entity entity;
    private EntityDamageEvent lastDamageEvent;

    public CraftEntity(CraftServer server, net.minecraft.world.entity.Entity entity) {
        this.server = server;
        this.entity = entity;
    }

    /** Creates the type of CraftEntity that fits the entity */
    public static CraftEntity getEntity(CraftServer server, net.minecraft.world.entity.Entity entity) {
        CraftEntity existing = ((EntityBridge) entity).traincarts$getBukkitEntityIfPresent();
        return existing != null ? existing : CraftEntityTypes.create(server, entity);
    }

    public net.minecraft.world.entity.Entity getHandle() {
        return entity;
    }

    public void setHandle(net.minecraft.world.entity.Entity entity) {
        this.entity = entity;
    }

    public CommandSourceStack getCommandSource() {
        ServerLevel level = (ServerLevel) entity.level();
        return new CommandSourceStack(level.getServer(), entity.position(), entity.getRotationVector(), level,
                LevelBasedPermissionSet.ALL, level.getServer(), entity);
    }

    @Override
    public Location getLocation() {
        return new Location(getWorld(), entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
    }

    @Override
    public Location getLocation(Location loc) {
        if (loc != null) {
            loc.setWorld(getWorld());
            loc.setX(entity.getX());
            loc.setY(entity.getY());
            loc.setZ(entity.getZ());
            loc.setYaw(entity.getYRot());
            loc.setPitch(entity.getXRot());
        }
        return loc;
    }

    @Override
    public void setVelocity(Vector velocity) {
        entity.setDeltaMovement(new Vec3(velocity.getX(), velocity.getY(), velocity.getZ()));
        entity.syncVelocity = true;
    }

    @Override
    public Vector getVelocity() {
        Vec3 velocity = entity.getDeltaMovement();
        return new Vector(velocity.x, velocity.y, velocity.z);
    }

    @Override
    public double getHeight() {
        return entity.getBbHeight();
    }

    @Override
    public double getWidth() {
        return entity.getBbWidth();
    }

    @Override
    public boolean isOnGround() {
        return entity.onGround();
    }

    @Override
    public World getWorld() {
        return CraftWorld.of(entity.level());
    }

    @Override
    public boolean teleport(Location location) {
        return teleport(location, TeleportCause.PLUGIN);
    }

    @Override
    public boolean teleport(Location location, TeleportCause cause) {
        if (entity.isRemoved() || entity.isVehicle()) {
            return false;
        }
        entity.stopRiding();
        if (location.getWorld() != null && !location.getWorld().equals(getWorld())) {
            return entity.teleport(new TeleportTransition(((CraftWorld) location.getWorld()).getHandle(),
                    new Vec3(location.getX(), location.getY(), location.getZ()), entity.getDeltaMovement(),
                    location.getYaw(), location.getPitch(), TeleportTransition.DO_NOTHING)) != null;
        }
        entity.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        entity.setYHeadRot(location.getYaw());
        return true;
    }

    @Override
    public boolean teleport(Entity destination) {
        return teleport(destination.getLocation());
    }

    @Override
    public List<Entity> getNearbyEntities(double x, double y, double z) {
        return ((CraftWorld) getWorld()).getEntities(entity, entity.getBoundingBox().inflate(x, y, z));
    }

    @Override
    public int getEntityId() {
        return entity.getId();
    }

    @Override
    public int getFireTicks() {
        return entity.getRemainingFireTicks();
    }

    @Override
    public int getMaxFireTicks() {
        return 20;
    }

    @Override
    public void setFireTicks(int ticks) {
        entity.setRemainingFireTicks(ticks);
    }

    @Override
    public void remove() {
        entity.discard();
    }

    @Override
    public boolean isDead() {
        return !entity.isAlive();
    }

    @Override
    public boolean isValid() {
        return entity.isAlive() && ((ServerLevel) entity.level()).getEntity(entity.getId()) == entity;
    }

    @Override
    public Server getServer() {
        return server;
    }

    @Override
    public Entity getPassenger() {
        return CraftWorld.toBukkit(entity.getFirstPassenger());
    }

    @Override
    public boolean setPassenger(Entity passenger) {
        eject();
        return addPassenger(passenger);
    }

    @Override
    public List<Entity> getPassengers() {
        List<Entity> passengers = new ArrayList<>(entity.getPassengers().size());
        for (net.minecraft.world.entity.Entity passenger : entity.getPassengers()) {
            passengers.add(CraftWorld.toBukkit(passenger));
        }
        return passengers;
    }

    @Override
    public boolean addPassenger(Entity passenger) {
        return passenger != this && ((CraftEntity) passenger).getHandle().startRiding(entity, true, true);
    }

    @Override
    public boolean removePassenger(Entity passenger) {
        net.minecraft.world.entity.Entity handle = ((CraftEntity) passenger).getHandle();
        if (handle.getVehicle() != entity) {
            return false;
        }
        handle.stopRiding();
        return handle.getVehicle() != entity;
    }

    @Override
    public boolean isEmpty() {
        return !entity.isVehicle();
    }

    @Override
    public boolean eject() {
        if (isEmpty()) {
            return false;
        }
        entity.ejectPassengers();
        return true;
    }

    @Override
    public float getFallDistance() {
        return (float) entity.fallDistance;
    }

    @Override
    public void setFallDistance(float distance) {
        entity.fallDistance = distance;
    }

    @Override
    public void setLastDamageCause(EntityDamageEvent event) {
        this.lastDamageEvent = event;
    }

    @Override
    public EntityDamageEvent getLastDamageCause() {
        return lastDamageEvent;
    }

    @Override
    public UUID getUniqueId() {
        return entity.getUUID();
    }

    @Override
    public int getTicksLived() {
        return entity.tickCount;
    }

    @Override
    public void setTicksLived(int value) {
        entity.tickCount = value;
    }

    @Override
    public void playEffect(EntityEffect type) {
        entity.level().broadcastEntityEvent(entity, type.getData());
    }

    @Override
    public EntityType getType() {
        return CraftEntityTypes.getType(entity);
    }

    @Override
    public boolean isInsideVehicle() {
        return entity.isPassenger();
    }

    @Override
    public boolean leaveVehicle() {
        if (!entity.isPassenger()) {
            return false;
        }
        entity.stopRiding();
        return !entity.isPassenger();
    }

    @Override
    public Entity getVehicle() {
        return CraftWorld.toBukkit(entity.getVehicle());
    }

    @Override
    public void setCustomName(String name) {
        entity.setCustomName(CraftChatMessage.fromStringOrNull(name));
    }

    @Override
    public String getCustomName() {
        return entity.getCustomName() == null ? null : CraftChatMessage.fromComponent(entity.getCustomName());
    }

    @Override
    public void setCustomNameVisible(boolean flag) {
        entity.setCustomNameVisible(flag);
    }

    @Override
    public boolean isCustomNameVisible() {
        return entity.isCustomNameVisible();
    }

    @Override
    public Set<String> getScoreboardTags() {
        return entity.entityTags();
    }

    @Override
    public boolean addScoreboardTag(String tag) {
        return entity.addTag(tag);
    }

    @Override
    public boolean removeScoreboardTag(String tag) {
        return entity.removeTag(tag);
    }

    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return () -> entity.customData.isEmpty();
    }

    @Override
    public void sendMessage(String message) {
    }

    @Override
    public void sendMessage(String... messages) {
        for (String message : messages) {
            sendMessage(message);
        }
    }

    @Override
    public String getName() {
        return CraftChatMessage.fromComponent(entity.getName());
    }

    @Override
    public boolean isOp() {
        return false;
    }

    @Override
    public void setOp(boolean value) {
    }

    @Override
    public boolean isPermissionSet(String name) {
        return CraftPermissions.lookup(entity, name) != null;
    }

    @Override
    public boolean hasPermission(String name) {
        return CraftPermissions.has(entity, isOp(), name);
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return CraftPermissions.has(entity, isOp(), perm);
    }

    @Override
    public Object getMetadataKey() {
        return getUniqueId();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CraftEntity other && other.entity == entity);
    }

    @Override
    public int hashCode() {
        return getUniqueId().hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{type=" + getType() + ", id=" + getEntityId() + ", uuid=" + getUniqueId() + "}";
    }
}
