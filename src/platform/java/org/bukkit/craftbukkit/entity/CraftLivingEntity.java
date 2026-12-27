package org.bukkit.craftbukkit.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Pose;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftEntityEquipment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;

public class CraftLivingEntity extends CraftEntity implements LivingEntity {

    public CraftLivingEntity(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.LivingEntity getHandle() {
        return (net.minecraft.world.entity.LivingEntity) entity;
    }

    @Override
    public void damage(double amount) {
        damage(amount, null);
    }

    @Override
    public void damage(double amount, Entity source) {
        DamageSource damageSource = entity.damageSources().generic();
        if (source instanceof CraftEntity craftSource) {
            damageSource = switch (craftSource.getHandle()) {
                case net.minecraft.world.entity.player.Player player -> entity.damageSources().playerAttack(player);
                case net.minecraft.world.entity.LivingEntity living -> entity.damageSources().mobAttack(living);
                default -> entity.damageSources().source(net.minecraft.world.damagesource.DamageTypes.GENERIC, craftSource.getHandle());
            };
        }
        entity.hurtServer((ServerLevel) entity.level(), damageSource, (float) amount);
    }

    @Override
    public double getHealth() {
        return Math.min(Math.max(0, getHandle().getHealth()), getHandle().getMaxHealth());
    }

    @Override
    public void setHealth(double health) {
        getHandle().setHealth((float) health);
        if (health <= 0.0) {
            getHandle().die(entity.damageSources().generic());
        }
    }

    @Override
    public double getEyeHeight() {
        return entity.getEyeHeight();
    }

    @Override
    public double getEyeHeight(boolean ignorePose) {
        return ignorePose ? entity.getEyeHeight(Pose.STANDING) : getEyeHeight();
    }

    @Override
    public Location getEyeLocation() {
        Location location = getLocation();
        location.setY(location.getY() + getEyeHeight());
        return location;
    }

    @Override
    public EntityEquipment getEquipment() {
        return new CraftEntityEquipment(getHandle());
    }

    @Override
    public boolean canUseEquipmentSlot(EquipmentSlot slot) {
        return getHandle().canUseSlot(CraftEquipmentSlot.getNMS(slot));
    }

    @Override
    public boolean isGliding() {
        return getHandle().isFallFlying();
    }

    @Override
    public void setGliding(boolean gliding) {
        entity.setSharedFlag(7, gliding);
    }

    @Override
    public boolean isCollidable() {
        return true;
    }

    @Override
    public boolean hasLineOfSight(Entity other) {
        return getHandle().hasLineOfSight(((CraftEntity) other).getHandle());
    }
}
