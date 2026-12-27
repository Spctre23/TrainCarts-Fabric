package org.bukkit.craftbukkit;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class CraftSound {

    private CraftSound() {
    }

    public static SoundEvent bukkitToMinecraft(Sound sound) {
        return BuiltInRegistries.SOUND_EVENT.getValue(CraftNamespacedKey.toMinecraft(sound.getKey()));
    }

    public static Holder<SoundEvent> bukkitToMinecraftHolder(Sound sound) {
        return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(bukkitToMinecraft(sound));
    }
}
