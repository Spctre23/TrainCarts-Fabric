package org.bukkit.craftbukkit;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import org.bukkit.Art;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

/** Painting variant */
public record CraftArt(NamespacedKey key) implements Art {

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    public static Art minecraftHolderToBukkit(Holder<PaintingVariant> holder) {
        return new CraftArt(CraftRegistry.getKey(Registries.PAINTING_VARIANT, holder));
    }

    public static Holder<PaintingVariant> bukkitToMinecraftHolder(Art art) {
        Optional<Holder.Reference<PaintingVariant>> holder = CraftRegistry.getMinecraftRegistry(Registries.PAINTING_VARIANT)
                .get(CraftNamespacedKey.toMinecraft(art.getKey()));
        return holder.orElseThrow(() -> new IllegalArgumentException("Unknown painting " + art.getKey()));
    }
}
