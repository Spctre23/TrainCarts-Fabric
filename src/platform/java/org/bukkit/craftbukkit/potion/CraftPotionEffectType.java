package org.bukkit.craftbukkit.potion;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.potion.PotionEffectType;

public final class CraftPotionEffectType {

    private CraftPotionEffectType() {
    }

    public static PotionEffectType minecraftToBukkit(MobEffect effect) {
        return PotionEffectType.getByKey(CraftNamespacedKey.fromMinecraft(BuiltInRegistries.MOB_EFFECT.getKey(effect)));
    }

    public static PotionEffectType minecraftHolderToBukkit(Holder<MobEffect> effect) {
        return minecraftToBukkit(effect.value());
    }

    public static MobEffect bukkitToMinecraft(PotionEffectType type) {
        return BuiltInRegistries.MOB_EFFECT.getValue(CraftNamespacedKey.toMinecraft(type.getKey()));
    }

    public static Holder<MobEffect> bukkitToMinecraftHolder(PotionEffectType type) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(bukkitToMinecraft(type));
    }
}
