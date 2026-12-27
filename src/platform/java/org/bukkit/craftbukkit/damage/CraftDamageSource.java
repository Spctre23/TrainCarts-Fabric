package org.bukkit.craftbukkit.damage;

import net.minecraft.world.damagesource.DamageSource;

public class CraftDamageSource {
    private final DamageSource handle;

    public CraftDamageSource(DamageSource handle) {
        this.handle = handle;
    }

    public DamageSource getHandle() {
        return handle;
    }
}
