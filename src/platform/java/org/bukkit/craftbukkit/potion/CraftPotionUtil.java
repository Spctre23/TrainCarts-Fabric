package org.bukkit.craftbukkit.potion;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class CraftPotionUtil {

    private CraftPotionUtil() {
    }

    public static PotionEffect toBukkit(MobEffectInstance effect) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("effect", effect.getEffect().getRegisteredName());
        values.put("duration", effect.getDuration());
        values.put("amplifier", effect.getAmplifier());
        values.put("ambient", effect.isAmbient());
        values.put("has-particles", effect.isVisible());
        values.put("has-icon", effect.showIcon());
        return new PotionEffect(values);
    }

    public static MobEffectInstance fromBukkit(PotionEffect effect) {
        Map<String, Object> values = effect.serialize();
        Object type = values.get("effect");
        MobEffect mobEffect;
        if (type instanceof Number id) {
            mobEffect = CraftPotionEffectType.bukkitToMinecraft(PotionEffectType.getById(id.intValue()));
        } else {
            mobEffect = BuiltInRegistries.MOB_EFFECT.getValue(Identifier.parse(String.valueOf(type)));
        }
        boolean particles = !Boolean.FALSE.equals(values.get("has-particles"));
        return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mobEffect), ((Number) values.getOrDefault("duration", 0)).intValue(),
                ((Number) values.getOrDefault("amplifier", 0)).intValue(), Boolean.TRUE.equals(values.get("ambient")), particles,
                values.containsKey("has-icon") ? Boolean.TRUE.equals(values.get("has-icon")) : particles);
    }
}
