package org.bukkit;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;

import org.bukkit.block.Block;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.util.Vector;

/** A mutable position and rotation in a World */
public class Location implements Cloneable, ConfigurationSerializable {
    private Reference<World> world;
    private double x, y, z;
    private float pitch, yaw;

    public Location(World world, double x, double y, double z) {
        this(world, x, y, z, 0.0f, 0.0f);
    }

    public Location(World world, double x, double y, double z, float yaw, float pitch) {
        setWorld(world);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public void setWorld(World world) {
        this.world = world == null ? null : new WeakReference<>(world);
    }

    public World getWorld() {
        if (this.world == null) {
            return null;
        }
        World world = this.world.get();
        if (world == null) {
            throw new IllegalArgumentException("World unloaded");
        }
        return world;
    }

    public Chunk getChunk() {
        return getWorld().getChunkAt(getBlockX() >> 4, getBlockZ() >> 4);
    }

    public Block getBlock() {
        return getWorld().getBlockAt(getBlockX(), getBlockY(), getBlockZ());
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public int getBlockX() {
        return locToBlock(x);
    }

    public int getBlockY() {
        return locToBlock(y);
    }

    public int getBlockZ() {
        return locToBlock(z);
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public Vector getDirection() {
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        double xz = Math.cos(pitchRad);
        return new Vector(-xz * Math.sin(yawRad), -Math.sin(pitchRad), xz * Math.cos(yawRad));
    }

    public Location setDirection(Vector vector) {
        double dx = vector.getX();
        double dz = vector.getZ();
        if (dx == 0.0 && dz == 0.0) {
            pitch = vector.getY() > 0 ? -90 : 90;
            return this;
        }
        double fullCircle = 2.0 * Math.PI;
        yaw = (float) Math.toDegrees((Math.atan2(-dx, dz) + fullCircle) % fullCircle);
        pitch = (float) Math.toDegrees(Math.atan(-vector.getY() / Math.sqrt(dx * dx + dz * dz)));
        return this;
    }

    private void checkSameWorld(Location other) {
        if (other == null || other.getWorld() != getWorld()) {
            throw new IllegalArgumentException("Cannot use Locations of differing worlds");
        }
    }

    public Location add(Location other) {
        checkSameWorld(other);
        return add(other.x, other.y, other.z);
    }

    public Location add(Vector vector) {
        return add(vector.getX(), vector.getY(), vector.getZ());
    }

    public Location add(double x, double y, double z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Location subtract(Location other) {
        checkSameWorld(other);
        return add(-other.x, -other.y, -other.z);
    }

    public Location subtract(Vector vector) {
        return add(-vector.getX(), -vector.getY(), -vector.getZ());
    }

    public Location subtract(double x, double y, double z) {
        return add(-x, -y, -z);
    }

    public Location multiply(double factor) {
        x *= factor;
        y *= factor;
        z *= factor;
        return this;
    }

    public double length() {
        return Math.sqrt(lengthSquared());
    }

    public double lengthSquared() {
        return x * x + y * y + z * z;
    }

    public double distance(Location other) {
        return Math.sqrt(distanceSquared(other));
    }

    public double distanceSquared(Location other) {
        if (other == null || other.getWorld() == null || getWorld() == null || other.getWorld() != getWorld()) {
            throw new IllegalArgumentException("Cannot measure distance between different or null worlds");
        }
        double dx = x - other.x, dy = y - other.y, dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public Vector toVector() {
        return new Vector(x, y, z);
    }

    public static int locToBlock(double loc) {
        return (int) Math.floor(loc);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Location other = (Location) o;
        World a = this.world == null ? null : this.world.get();
        World b = other.world == null ? null : other.world.get();
        return (a == null ? b == null : a.equals(b))
                && Double.doubleToLongBits(x) == Double.doubleToLongBits(other.x)
                && Double.doubleToLongBits(y) == Double.doubleToLongBits(other.y)
                && Double.doubleToLongBits(z) == Double.doubleToLongBits(other.z)
                && Float.floatToIntBits(pitch) == Float.floatToIntBits(other.pitch)
                && Float.floatToIntBits(yaw) == Float.floatToIntBits(other.yaw);
    }

    @Override
    public int hashCode() {
        World world = this.world == null ? null : this.world.get();
        int hash = 57 + (world == null ? 0 : world.hashCode());
        hash = 19 * hash + Double.hashCode(x);
        hash = 19 * hash + Double.hashCode(y);
        hash = 19 * hash + Double.hashCode(z);
        hash = 19 * hash + Float.hashCode(pitch);
        return 19 * hash + Float.hashCode(yaw);
    }

    @Override
    public Location clone() {
        try {
            return (Location) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public String toString() {
        World world = this.world == null ? null : this.world.get();
        return "Location{world=" + world + ",x=" + x + ",y=" + y + ",z=" + z + ",pitch=" + pitch + ",yaw=" + yaw + '}';
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> data = new LinkedHashMap<>();
        if (world != null) {
            data.put("world", getWorld().getName());
        }
        data.put("x", x);
        data.put("y", y);
        data.put("z", z);
        data.put("yaw", yaw);
        data.put("pitch", pitch);
        return data;
    }

    public static Location deserialize(Map<String, Object> args) {
        World world = args.containsKey("world") ? Bukkit.getWorld((String) args.get("world")) : null;
        return new Location(world, num(args, "x"), num(args, "y"), num(args, "z"), (float) num(args, "yaw"), (float) num(args, "pitch"));
    }

    private static double num(Map<String, Object> args, String key) {
        return ((Number) args.get(key)).doubleValue();
    }
}
