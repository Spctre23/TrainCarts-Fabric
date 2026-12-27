package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Projectile;
import org.bukkit.projectiles.ProjectileSource;

public class CraftProjectile extends CraftEntity implements Projectile {

    public CraftProjectile(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    @Override
    public ProjectileSource getShooter() {
        return CraftWorld.toBukkit(((net.minecraft.world.entity.projectile.Projectile) entity).getOwner()) instanceof ProjectileSource source ? source : null;
    }

    public static class CraftArrow extends CraftProjectile implements Arrow {
        public CraftArrow(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }
}
