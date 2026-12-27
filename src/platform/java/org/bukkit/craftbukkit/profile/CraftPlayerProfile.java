package org.bukkit.craftbukkit.profile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.world.item.component.ResolvableProfile;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.SerializableAs;

/** Owner of a player head as saved in the item meta of Spigot and Paper servers */
@SerializableAs("PlayerProfile")
public final class CraftPlayerProfile implements ConfigurationSerializable {
    private final UUID uniqueId;
    private final String name;
    private final PropertyMap properties;

    private CraftPlayerProfile(UUID uniqueId, String name, PropertyMap properties) {
        this.uniqueId = uniqueId;
        this.name = name;
        this.properties = properties;
    }

    public static CraftPlayerProfile deserialize(Map<String, Object> map) {
        UUID uniqueId = map.get("uniqueId") == null ? null : UUID.fromString(map.get("uniqueId").toString());
        String name = map.get("name") == null ? null : map.get("name").toString();
        ImmutableMultimap.Builder<String, Property> properties = ImmutableMultimap.builder();
        if (map.get("properties") instanceof List<?> list) {
            for (Object entry : list) {
                if (entry instanceof Map<?, ?> values && values.get("name") != null && values.get("value") != null) {
                    Object signature = values.get("signature");
                    properties.put(values.get("name").toString(),
                            new Property(values.get("name").toString(), values.get("value").toString(), signature == null ? null : signature.toString()));
                }
            }
        }
        return new CraftPlayerProfile(uniqueId, name, new PropertyMap(properties.build()));
    }

    public ResolvableProfile toComponent() {
        if (properties.isEmpty()) {
            return uniqueId != null ? ResolvableProfile.createUnresolved(uniqueId) : ResolvableProfile.createUnresolved(name == null ? "" : name);
        }
        return ResolvableProfile.createResolved(new GameProfile(uniqueId == null ? net.minecraft.util.Util.NIL_UUID : uniqueId, name == null ? "" : name, properties));
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> result = new LinkedHashMap<>();
        if (uniqueId != null) {
            result.put("uniqueId", uniqueId.toString());
        }
        if (name != null) {
            result.put("name", name);
        }
        result.put("properties", properties.values().stream().map(property -> {
            Map<String, Object> values = new LinkedHashMap<>();
            values.put("name", property.name());
            values.put("value", property.value());
            if (property.signature() != null) {
                values.put("signature", property.signature());
            }
            return values;
        }).toList());
        return result;
    }
}
