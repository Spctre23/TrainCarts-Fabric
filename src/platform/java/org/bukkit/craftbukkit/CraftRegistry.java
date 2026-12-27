package org.bukkit.craftbukkit;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Bukkit;

/** Access to the registries of the running server */
public final class CraftRegistry {
    private static RegistryAccess registry;

    private CraftRegistry() {
    }

    public static void setMinecraftRegistry(RegistryAccess registry) {
        CraftRegistry.registry = registry;
    }

    public static RegistryAccess getMinecraftRegistry() {
        if (registry == null) {
            registry = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        }
        return registry;
    }

    public static <T> Registry<T> getMinecraftRegistry(ResourceKey<Registry<T>> key) {
        return getMinecraftRegistry().lookupOrThrow(key);
    }

    /** Key of an element of a registry, null if it is not registered */
    public static <T> org.bukkit.NamespacedKey getKey(ResourceKey<Registry<T>> registryKey, Holder<T> holder) {
        return holder.unwrapKey().map(key -> org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(key.identifier())).orElse(null);
    }
}
