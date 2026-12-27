package org.bukkit.craftbukkit;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.Particle;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class CraftParticle {

    private CraftParticle() {
    }

    /** Options of particles that need no additional data, null for other particles */
    public static ParticleOptions createParticleParam(Particle particle) {
        return BuiltInRegistries.PARTICLE_TYPE.getValue(CraftNamespacedKey.toMinecraft(particle.getKey())) instanceof ParticleOptions options ? options : null;
    }
}
