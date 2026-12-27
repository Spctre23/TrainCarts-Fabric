package org.bukkit.craftbukkit.inventory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Bukkit item stack that directly operates on a Minecraft item stack */
public final class CraftItemStack extends ItemStack {
    // Name of this field is used by BKCommonLib
    net.minecraft.world.item.ItemStack handle;

    private CraftItemStack(net.minecraft.world.item.ItemStack handle) {
        this.handle = handle;
    }

    public static CraftItemStack create(Material type, int amount, short damage) {
        CraftItemStack stack = new CraftItemStack(new net.minecraft.world.item.ItemStack(itemOf(type), amount));
        if (damage != 0) {
            stack.setDurability(damage);
        }
        return stack;
    }

    private static Item itemOf(Material type) {
        Item item = type == null ? null : CraftMagicNumbers.getItem(type);
        return item == null ? Items.AIR : item;
    }

    private static net.minecraft.world.item.ItemStack unwrap(ItemStack stack) {
        return stack == null ? net.minecraft.world.item.ItemStack.EMPTY : stack.getCraftItemStack().handle;
    }

    /** Makes a copy of the Minecraft item stack, an empty one for null */
    public static net.minecraft.world.item.ItemStack asNMSCopy(ItemStack original) {
        return unwrap(original).copy();
    }

    public static CraftItemStack asCraftCopy(ItemStack original) {
        return new CraftItemStack(asNMSCopy(original));
    }

    public static CraftItemStack asCraftMirror(net.minecraft.world.item.ItemStack original) {
        return new CraftItemStack(original == null ? net.minecraft.world.item.ItemStack.EMPTY : original);
    }

    public static ItemStack asBukkitCopy(net.minecraft.world.item.ItemStack original) {
        return new CraftItemStack(original.copy());
    }

    /** Live view of an item, or null if there is none */
    public static ItemStack asInventoryItem(net.minecraft.world.item.ItemStack item) {
        return item == null || item.isEmpty() ? null : new CraftItemStack(item);
    }

    @Override
    public CraftItemStack getCraftItemStack() {
        return this;
    }

    public net.minecraft.world.item.ItemStack getHandle() {
        return handle;
    }

    @Override
    public Material getType() {
        return handle.isEmpty() ? Material.AIR : CraftMagicNumbers.getMaterial(handle.getItem());
    }

    @Override
    public void setType(Material type) {
        if (getType() == type) {
            return;
        }
        Item item = itemOf(type);
        handle = handle.isEmpty() || item == Items.AIR
                ? new net.minecraft.world.item.ItemStack(item, Math.max(1, handle.getCount()))
                : handle.transmuteCopy(item);
    }

    @Override
    public int getAmount() {
        return handle.getCount();
    }

    @Override
    public void setAmount(int amount) {
        if (handle != net.minecraft.world.item.ItemStack.EMPTY) {
            handle.setCount(amount);
        }
    }

    @Override
    public void setDurability(short durability) {
        if (handle.isDamageableItem()) {
            handle.setDamageValue(durability);
        }
    }

    @Override
    public short getDurability() {
        return (short) handle.getDamageValue();
    }

    @Override
    public int getMaxStackSize() {
        return handle.getMaxStackSize();
    }

    @Override
    public boolean isSimilar(ItemStack stack) {
        return stack != null && net.minecraft.world.item.ItemStack.isSameItemSameComponents(handle, unwrap(stack));
    }

    @Override
    public Map<Enchantment, Integer> getEnchantments() {
        return readEnchantments(handle);
    }

    static Map<Enchantment, Integer> readEnchantments(net.minecraft.world.item.ItemStack handle) {
        ItemEnchantments enchantments = handle.getEnchantments();
        if (enchantments.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Enchantment, Integer> result = new LinkedHashMap<>();
        for (Object2IntMap.Entry<Holder<net.minecraft.world.item.enchantment.Enchantment>> entry : enchantments.entrySet()) {
            Enchantment enchantment = CraftEnchantment.minecraftHolderToBukkit(entry.getKey());
            if (enchantment != null) {
                result.put(enchantment, entry.getIntValue());
            }
        }
        return result;
    }

    @Override
    public void addEnchantment(Enchantment ench, int level) {
        addUnsafeEnchantment(ench, level);
    }

    @Override
    public void addUnsafeEnchantment(Enchantment ench, int level) {
        CraftEnchantment.bukkitToMinecraftHolder(ench).ifPresent(holder -> handle.enchant(holder, level));
    }

    @Override
    public ItemMeta getItemMeta() {
        return CraftMetaItem.of(handle);
    }

    @Override
    public boolean hasItemMeta() {
        return !handle.isEmpty() && !handle.getComponentsPatch().isEmpty();
    }

    @Override
    public boolean setItemMeta(ItemMeta itemMeta) {
        if (handle.isEmpty()) {
            return false;
        }
        if (itemMeta == null) {
            handle.components.clearPatch();
        } else {
            ((CraftMetaItem) itemMeta).applyTo(handle);
        }
        return true;
    }

    @Override
    public ItemStack clone() {
        return new CraftItemStack(handle.copy());
    }

    @Override
    public int hashCode() {
        return 31 * net.minecraft.world.item.ItemStack.hashItemAndComponents(handle) + getAmount();
    }

    static DynamicOps<Tag> nbtOps() {
        return CraftRegistry.getMinecraftRegistry().createSerializationContext(NbtOps.INSTANCE);
    }

    /**
     * Uses the same format as Paper: the id, count and data components of the item, together with the version
     * of the game. Items saved this way remain readable after updating the game.
     */
    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("DataVersion", CraftMagicNumbers.INSTANCE.getDataVersion());
        if (handle.isEmpty()) {
            result.put("id", "minecraft:air");
            result.put("count", 1);
        } else {
            CompoundTag tag = (CompoundTag) net.minecraft.world.item.ItemStack.CODEC.encodeStart(nbtOps(), handle.copyWithCount(1)).getOrThrow();
            result.put("id", tag.getStringOr("id", "minecraft:air"));
            result.put("count", handle.getCount());
            tag.getCompound("components").ifPresent(components -> {
                Map<String, Object> values = new LinkedHashMap<>();
                components.keySet().stream().sorted().forEach(key -> values.put(key, components.get(key).toString()));
                result.put("components", values);
            });
        }
        result.put("schema_version", 1);
        return result;
    }

    public static ItemStack deserialize(Map<String, Object> args) {
        try {
            return args.containsKey("id") ? deserializeComponents(args) : deserializeBukkit(args);
        } catch (RuntimeException ex) {
            org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Failed to load item " + args, ex);
            return new CraftItemStack(net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    private static ItemStack deserializeComponents(Map<String, Object> args) {
        String id = String.valueOf(args.get("id"));
        if (id.equals("minecraft:air") || id.equals("air")) {
            return new CraftItemStack(net.minecraft.world.item.ItemStack.EMPTY);
        }
        int count = args.get("count") instanceof Number number ? number.intValue() : 1;
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putInt("count", 1);
        if (args.get("components") instanceof Map<?, ?> components) {
            CompoundTag componentsTag = new CompoundTag();
            components.forEach((key, value) -> componentsTag.put(key.toString(), parseTag(value.toString())));
            tag.put("components", componentsTag);
        }
        int version = args.get("DataVersion") instanceof Number number ? number.intValue() : CraftMagicNumbers.INSTANCE.getDataVersion();
        return new CraftItemStack(load(tag, version).copyWithCount(count));
    }

    static Tag parseTag(String snbt) {
        try {
            return TagParser.create(NbtOps.INSTANCE).parseFully(snbt);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException ex) {
            throw new IllegalArgumentException("Invalid item data: " + snbt, ex);
        }
    }

    /** Loads an item of any version of the game */
    static net.minecraft.world.item.ItemStack load(CompoundTag tag, int version) {
        Dynamic<Tag> updated = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, tag),
                version, CraftMagicNumbers.INSTANCE.getDataVersion());
        return net.minecraft.world.item.ItemStack.CODEC.parse(nbtOps(), updated.getValue()).resultOrPartial(error -> org.bukkit.Bukkit.getLogger()
                .warning("Failed to fully load item " + tag + ": " + error)).orElse(net.minecraft.world.item.ItemStack.EMPTY);
    }

    /** Loads items saved by Spigot, and by older versions of Paper */
    private static ItemStack deserializeBukkit(Map<String, Object> args) {
        int version = args.get("v") instanceof Number number ? number.intValue() : -1;
        int amount = args.get("amount") instanceof Number number ? number.intValue() : 1;
        String typeName = String.valueOf(args.get("type"));
        Material type = Material.matchMaterial(typeName);
        if (type == null) {
            // Item could have been renamed since
            Dynamic<Tag> updated = DataFixers.getDataFixer().update(References.ITEM_NAME,
                    new Dynamic<>(NbtOps.INSTANCE, net.minecraft.nbt.StringTag.valueOf("minecraft:" + typeName.toLowerCase(java.util.Locale.ROOT))),
                    Math.max(version, 1519), CraftMagicNumbers.INSTANCE.getDataVersion());
            type = Material.matchMaterial(updated.asString(typeName));
        }
        if (type == null && version == -1) {
            type = Material.getMaterial("LEGACY_" + typeName);
        }
        if (type == null) {
            throw new IllegalArgumentException("Unknown item type " + typeName);
        }
        if (version == -1 && !type.isLegacy() && Material.getMaterial("LEGACY_" + typeName) != null) {
            type = Material.getMaterial("LEGACY_" + typeName);
        }
        short damage = args.get("damage") instanceof Number number ? number.shortValue() : 0;
        if (type.isLegacy()) {
            type = org.bukkit.craftbukkit.legacy.CraftLegacy.fromLegacy(type.getNewData((byte) damage));
        }
        CraftItemStack stack = create(type, amount, damage);
        if (args.get("enchantments") instanceof Map<?, ?> enchantments) {
            enchantments.forEach((key, level) -> stack.addUnsafeEnchantment(CraftMetaItem.enchantmentByName(key.toString()), ((Number) level).intValue()));
        }
        if (args.get("meta") instanceof CraftMetaItem meta) {
            stack.setItemMeta(meta);
        } else if (args.get("meta") instanceof Map<?, ?> values) {
            Map<String, Object> metaValues = new LinkedHashMap<>();
            values.forEach((key, value) -> metaValues.put(key.toString(), value));
            stack.setItemMeta(SerializableMeta.deserialize(metaValues));
        }
        if (damage != 0) {
            stack.setDurability(damage);
        }
        return stack;
    }

    static String idOf(Material material) {
        return CraftNamespacedKey.toMinecraft(material.getKey()).toString();
    }

    static Integer customModelData(net.minecraft.world.item.ItemStack item) {
        var data = item.get(DataComponents.CUSTOM_MODEL_DATA);
        Float value = data == null ? null : data.getFloat(0);
        return value == null ? null : value.intValue();
    }
}
