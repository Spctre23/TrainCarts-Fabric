package org.bukkit.craftbukkit.entity;

import com.bergerkiller.bukkit.tc.fabric.bridge.MinecartBridge;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.minecart.StorageMinecart;
import org.bukkit.inventory.Inventory;
import org.bukkit.util.Vector;

public class CraftMinecart extends CraftEntity implements Minecart {
    // Not settings of Minecraft. The maximum speed is applied to the minecart by a mixin, TrainCarts applies the others.
    private boolean slowWhenEmpty = true;
    private Vector flyingVelocityMod = new Vector(0.95, 0.95, 0.95);
    private Vector derailedVelocityMod = new Vector(0.5, 0.5, 0.5);

    public CraftMinecart(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    @Override
    public AbstractMinecart getHandle() {
        return (AbstractMinecart) entity;
    }

    @Override
    public void setHandle(net.minecraft.world.entity.Entity entity) {
        double maxSpeed = getMaxSpeed();
        super.setHandle(entity);
        setMaxSpeed(maxSpeed);
    }

    @Override
    public void setDamage(double damage) {
        getHandle().setDamage((float) damage);
    }

    @Override
    public double getDamage() {
        return getHandle().getDamage();
    }

    @Override
    public double getMaxSpeed() {
        return ((MinecartBridge) entity).traincarts$getMaxSpeed();
    }

    @Override
    public void setMaxSpeed(double speed) {
        if (speed >= 0.0) {
            ((MinecartBridge) entity).traincarts$setMaxSpeed(speed);
        }
    }

    @Override
    public boolean isSlowWhenEmpty() {
        return slowWhenEmpty;
    }

    @Override
    public void setSlowWhenEmpty(boolean slow) {
        this.slowWhenEmpty = slow;
    }

    @Override
    public Vector getFlyingVelocityMod() {
        return flyingVelocityMod.clone();
    }

    @Override
    public void setFlyingVelocityMod(Vector flying) {
        this.flyingVelocityMod = flying.clone();
    }

    @Override
    public Vector getDerailedVelocityMod() {
        return derailedVelocityMod.clone();
    }

    @Override
    public void setDerailedVelocityMod(Vector derailed) {
        this.derailedVelocityMod = derailed.clone();
    }

    public static class Rideable extends CraftMinecart implements RideableMinecart {
        public Rideable(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Storage extends CraftMinecart implements StorageMinecart {
        public Storage(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }

        @Override
        public Inventory getInventory() {
            return new CraftInventory((Container) entity);
        }
    }

    public static class Hopper extends CraftMinecart implements HopperMinecart {
        public Hopper(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }

        @Override
        public Inventory getInventory() {
            return new CraftInventory((Container) entity);
        }
    }

    public static class Powered extends CraftMinecart implements PoweredMinecart {
        public Powered(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Command extends CraftMinecart implements CommandMinecart {
        public Command(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Spawner extends CraftMinecart implements SpawnerMinecart {
        public Spawner(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Explosive extends CraftMinecart implements ExplosiveMinecart {
        public Explosive(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }
}
