package org.bukkit.craftbukkit.enchantments;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.enchantments.Enchantment;

public final class CraftEnchantment {

    private CraftEnchantment() {
    }

    public static Enchantment minecraftHolderToBukkit(Holder<net.minecraft.world.item.enchantment.Enchantment> holder) {
        NamespacedKey key = CraftRegistry.getKey(Registries.ENCHANTMENT, holder);
        return key == null ? null : Enchantment.getByKey(key);
    }

    /** Empty if a datapack removed the enchantment */
    public static Optional<Holder.Reference<net.minecraft.world.item.enchantment.Enchantment>> bukkitToMinecraftHolder(Enchantment enchantment) {
        return CraftRegistry.getMinecraftRegistry(Registries.ENCHANTMENT).get(CraftNamespacedKey.toMinecraft(enchantment.getKey()));
    }
}
