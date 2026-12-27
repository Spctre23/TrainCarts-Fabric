package org.bukkit.craftbukkit.inventory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.EntityBlock;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.inventory.components.CraftCustomModelDataComponent;
import org.bukkit.craftbukkit.profile.CraftPlayerProfile;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;

/** Copy of the data components of an item. All components are preserved, also those that have no method here. */
public class CraftMetaItem implements ItemMeta {
    /** First version of the game that stores data components */
    private static final int VERSION_DATA_COMPONENTS = 3837;

    private static final Map<ItemFlag, List<DataComponentType<?>>> HIDDEN_BY_FLAG = new EnumMap<>(ItemFlag.class);
    static {
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_ENCHANTS, List.of(DataComponents.ENCHANTMENTS));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_ATTRIBUTES, List.of(DataComponents.ATTRIBUTE_MODIFIERS));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_UNBREAKABLE, List.of(DataComponents.UNBREAKABLE));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_DESTROYS, List.of(DataComponents.CAN_BREAK));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_PLACED_ON, List.of(DataComponents.CAN_PLACE_ON));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_DYE, List.of(DataComponents.DYED_COLOR));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_ARMOR_TRIM, List.of(DataComponents.TRIM));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_STORED_ENCHANTS, List.of(DataComponents.STORED_ENCHANTMENTS));
        HIDDEN_BY_FLAG.put(ItemFlag.HIDE_ADDITIONAL_TOOLTIP, List.of(DataComponents.BANNER_PATTERNS, DataComponents.BEES,
                DataComponents.BLOCK_ENTITY_DATA, DataComponents.BLOCK_STATE, DataComponents.BUNDLE_CONTENTS, DataComponents.CHARGED_PROJECTILES,
                DataComponents.CONTAINER, DataComponents.CONTAINER_LOOT, DataComponents.FIREWORK_EXPLOSION, DataComponents.FIREWORKS,
                DataComponents.INSTRUMENT, DataComponents.MAP_ID, DataComponents.PAINTING_VARIANT, DataComponents.POT_DECORATIONS,
                DataComponents.POTION_CONTENTS, DataComponents.TROPICAL_FISH_PATTERN, DataComponents.WRITTEN_BOOK_CONTENT));
    }

    /** Holds the components. Its item type and amount play no role. */
    protected final ItemStack data;

    protected CraftMetaItem(ItemStack data) {
        this.data = data;
    }

    static CraftMetaItem of(ItemStack item) {
        if (item.isEmpty()) {
            return null;
        }
        ItemStack copy = item.copyWithCount(1);
        return item.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof EntityBlock
                ? new CraftMetaBlockState(copy) : new CraftMetaItem(copy);
    }

    void applyTo(ItemStack target) {
        target.components.restorePatch(data.getComponentsPatch());
    }

    @Override
    public boolean hasDisplayName() {
        return data.has(DataComponents.CUSTOM_NAME);
    }

    @Override
    public String getDisplayName() {
        return CraftChatMessage.fromComponent(data.getCustomName());
    }

    @Override
    public void setDisplayName(String name) {
        setName(name == null ? null : CraftChatMessage.fromStringOrEmpty(name));
    }

    private void setName(Component name) {
        if (name == null) {
            data.remove(DataComponents.CUSTOM_NAME);
        } else {
            data.set(DataComponents.CUSTOM_NAME, name);
        }
    }

    @Override
    public boolean hasLore() {
        ItemLore lore = data.get(DataComponents.LORE);
        return lore != null && !lore.lines().isEmpty();
    }

    @Override
    public List<String> getLore() {
        if (!hasLore()) {
            return null;
        }
        List<String> lines = new ArrayList<>();
        for (Component line : data.get(DataComponents.LORE).lines()) {
            lines.add(CraftChatMessage.fromComponent(line));
        }
        return lines;
    }

    @Override
    public void setLore(List<String> lore) {
        if (lore == null || lore.isEmpty()) {
            data.remove(DataComponents.LORE);
            return;
        }
        data.set(DataComponents.LORE, new ItemLore(lore.stream().map(CraftChatMessage::fromStringOrEmpty).toList()));
    }

    @Override
    public boolean hasEnchants() {
        return data.isEnchanted();
    }

    @Override
    public boolean hasEnchant(Enchantment ench) {
        return getEnchants().containsKey(ench);
    }

    @Override
    public Map<Enchantment, Integer> getEnchants() {
        return CraftItemStack.readEnchantments(data);
    }

    @Override
    public void addItemFlags(ItemFlag... itemFlags) {
        setHidden(true, itemFlags);
    }

    @Override
    public void removeItemFlags(ItemFlag... itemFlags) {
        setHidden(false, itemFlags);
    }

    private void setHidden(boolean hidden, ItemFlag... itemFlags) {
        TooltipDisplay display = data.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        for (ItemFlag flag : itemFlags) {
            for (DataComponentType<?> component : HIDDEN_BY_FLAG.get(flag)) {
                display = display.withHidden(component, hidden);
            }
        }
        data.set(DataComponents.TOOLTIP_DISPLAY, display);
    }

    @Override
    public Set<ItemFlag> getItemFlags() {
        Set<ItemFlag> flags = EnumSet.noneOf(ItemFlag.class);
        for (ItemFlag flag : ItemFlag.values()) {
            if (hasItemFlag(flag)) {
                flags.add(flag);
            }
        }
        return flags;
    }

    @Override
    public boolean hasItemFlag(ItemFlag flag) {
        TooltipDisplay display = data.get(DataComponents.TOOLTIP_DISPLAY);
        return display != null && display.hiddenComponents().containsAll(HIDDEN_BY_FLAG.get(flag));
    }

    @Override
    public boolean hasCustomModelData() {
        return CraftItemStack.customModelData(data) != null;
    }

    @Override
    public int getCustomModelData() {
        Integer value = CraftItemStack.customModelData(data);
        if (value == null) {
            throw new IllegalStateException("The item has no custom model data");
        }
        return value;
    }

    @Override
    public void setCustomModelData(Integer value) {
        if (value == null) {
            data.remove(DataComponents.CUSTOM_MODEL_DATA);
        } else {
            data.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(value.floatValue()), List.of(), List.of(), List.of()));
        }
    }

    @Override
    public ItemMeta clone() {
        return of(data);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftMetaItem other && other.data.getComponentsPatch().equals(data.getComponentsPatch());
    }

    @Override
    public int hashCode() {
        return data.getComponentsPatch().hashCode();
    }

    @Override
    public String toString() {
        return "UNSPECIFIC_META:" + data.getComponentsPatch();
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("meta-type", "UNSPECIFIC");
        CompoundTag components = (CompoundTag) DataComponentPatch.CODEC.encodeStart(CraftItemStack.nbtOps(), data.getComponentsPatch()).getOrThrow();
        if (!components.isEmpty()) {
            Map<String, Object> values = new LinkedHashMap<>();
            components.keySet().stream().sorted().forEach(key -> values.put(key, components.get(key).toString()));
            result.put("components", values);
            result.put("DataVersion", org.bukkit.craftbukkit.util.CraftMagicNumbers.INSTANCE.getDataVersion());
        }
        return result;
    }

    /** Loads what was saved by {@link #serialize()}, and the item meta of Spigot and Paper servers */
    static CraftMetaItem deserialize(Map<String, Object> map) {
        ItemStack item = new ItemStack(Items.STONE);
        if (map.get("components") instanceof Map<?, ?> components) {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:stone");
            tag.putInt("count", 1);
            CompoundTag componentsTag = new CompoundTag();
            components.forEach((key, value) -> componentsTag.put(key.toString(), CraftItemStack.parseTag(value.toString())));
            tag.put("components", componentsTag);
            int version = map.get("DataVersion") instanceof Number number ? number.intValue()
                    : org.bukkit.craftbukkit.util.CraftMagicNumbers.INSTANCE.getDataVersion();
            item = CraftItemStack.load(tag, version);
        }
        for (String key : List.of("internal", "custom")) {
            CompoundTag tag = map.get(key) instanceof String encoded ? decode(encoded) : null;
            if (tag == null) {
                continue;
            }
            if (key.equals("custom")) {
                item.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            } else {
                // Tag of an item before data components existed. Let the data converter deal with it.
                CompoundTag old = new CompoundTag();
                old.putString("id", String.valueOf(map.get("meta-type")).equals("SKULL") ? "minecraft:player_head" : "minecraft:stone");
                old.putByte("Count", (byte) 1);
                old.put("tag", tag);
                ItemStack loaded = CraftItemStack.load(old, VERSION_DATA_COMPONENTS - 1);
                if (!loaded.isEmpty()) {
                    item.applyComponents(loaded.getComponentsPatch());
                }
            }
        }
        CraftMetaItem meta = new CraftMetaItem(item);
        if (map.get("display-name") != null) {
            meta.setName(parseText(map.get("display-name").toString()));
        }
        if (map.get("item-name") != null) {
            item.set(DataComponents.ITEM_NAME, parseText(map.get("item-name").toString()));
        }
        if (map.get("lore") instanceof Collection<?> lore && !lore.isEmpty()) {
            item.set(DataComponents.LORE, new ItemLore(lore.stream().map(line -> parseText(line.toString())).toList()));
        }
        if (map.get("enchants") instanceof Map<?, ?> enchants) {
            for (Map.Entry<?, ?> entry : enchants.entrySet()) {
                int level = ((Number) entry.getValue()).intValue();
                ItemStack target = item;
                CraftEnchantment.bukkitToMinecraftHolder(enchantmentByName(entry.getKey().toString())).ifPresent(holder -> target.enchant(holder, level));
            }
        }
        if (map.get("Damage") instanceof Number damage && damage.intValue() != 0) {
            item.set(DataComponents.DAMAGE, damage.intValue());
        }
        if (map.get("custom-model-data") instanceof Number number) {
            item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(number.floatValue()), List.of(), List.of(), List.of()));
        } else if (map.get("custom-model-data") instanceof CraftCustomModelDataComponent component) {
            item.set(DataComponents.CUSTOM_MODEL_DATA, component.getHandle());
        }
        if (map.get("item-model") != null && Identifier.tryParse(map.get("item-model").toString()) != null) {
            item.set(DataComponents.ITEM_MODEL, Identifier.parse(map.get("item-model").toString()));
        }
        if (Boolean.TRUE.equals(map.get("Unbreakable"))) {
            item.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        }
        if (map.get("skull-owner") instanceof CraftPlayerProfile profile) {
            item.set(DataComponents.PROFILE, profile.toComponent());
        } else if (map.get("skull-owner") instanceof String name && !name.isEmpty()) {
            item.set(DataComponents.PROFILE, net.minecraft.world.item.component.ResolvableProfile.createUnresolved(name));
        }
        if (map.get("color") instanceof org.bukkit.Color color) {
            item.set(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(color.asRGB()));
        }
        if (map.get("map-id") instanceof Number id) {
            item.set(DataComponents.MAP_ID, new net.minecraft.world.level.saveddata.maps.MapId(id.intValue()));
        }
        if (map.get("ItemFlags") instanceof Collection<?> flags) {
            for (Object flag : flags) {
                String name = flag.toString().equals("HIDE_POTION_EFFECTS") ? "HIDE_ADDITIONAL_TOOLTIP" : flag.toString();
                try {
                    meta.addItemFlags(ItemFlag.valueOf(name));
                } catch (IllegalArgumentException ex) {
                    // Flag that no longer exists
                }
            }
        }
        return meta;
    }

    private static CompoundTag decode(String base64) {
        try {
            return NbtIo.readCompressed(new ByteArrayInputStream(Base64.getDecoder().decode(base64)), NbtAccounter.unlimitedHeap());
        } catch (IOException | IllegalArgumentException ex) {
            org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.WARNING, "Failed to load custom data of an item", ex);
            return null;
        }
    }

    /** Text was saved as json since Minecraft 1.13, and as text with color codes before that */
    private static Component parseText(String text) {
        if (text.startsWith("{") || text.startsWith("\"") || text.startsWith("[")) {
            try {
                JsonElement json = JsonParser.parseString(text);
                return ComponentSerialization.CODEC.parse(CraftRegistry.getMinecraftRegistry().createSerializationContext(JsonOps.INSTANCE), json)
                        .result().orElseGet(() -> CraftChatMessage.fromStringOrEmpty(text));
            } catch (JsonParseException ex) {
                // Not json after all
            }
        }
        return CraftChatMessage.fromStringOrEmpty(text);
    }

    private static final Map<String, String> OLD_ENCHANTMENT_NAMES = Map.ofEntries(
            Map.entry("PROTECTION_ENVIRONMENTAL", "protection"), Map.entry("PROTECTION_FIRE", "fire_protection"),
            Map.entry("PROTECTION_FALL", "feather_falling"), Map.entry("PROTECTION_EXPLOSIONS", "blast_protection"),
            Map.entry("PROTECTION_PROJECTILE", "projectile_protection"), Map.entry("OXYGEN", "respiration"),
            Map.entry("WATER_WORKER", "aqua_affinity"), Map.entry("DAMAGE_ALL", "sharpness"), Map.entry("DAMAGE_UNDEAD", "smite"),
            Map.entry("DAMAGE_ARTHROPODS", "bane_of_arthropods"), Map.entry("LOOT_BONUS_MOBS", "looting"),
            Map.entry("SWEEPING_EDGE", "sweeping_edge"), Map.entry("DIG_SPEED", "efficiency"), Map.entry("DURABILITY", "unbreaking"),
            Map.entry("LOOT_BONUS_BLOCKS", "fortune"), Map.entry("ARROW_DAMAGE", "power"), Map.entry("ARROW_KNOCKBACK", "punch"),
            Map.entry("ARROW_FIRE", "flame"), Map.entry("ARROW_INFINITE", "infinity"), Map.entry("LUCK", "luck_of_the_sea"));

    static Enchantment enchantmentByName(String name) {
        String key = OLD_ENCHANTMENT_NAMES.getOrDefault(name, name.toLowerCase(Locale.ROOT));
        return Enchantment.getByKey(NamespacedKey.fromString(key));
    }
}
