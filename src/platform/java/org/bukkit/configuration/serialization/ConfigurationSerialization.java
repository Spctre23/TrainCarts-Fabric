package org.bukkit.configuration.serialization;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.block.banner.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.util.Vector;

/** Registry of the types that can be stored in a configuration */
public final class ConfigurationSerialization {
    public static final String SERIALIZED_TYPE_KEY = "==";

    private static final Map<String, Class<? extends ConfigurationSerializable>> ALIASES = new ConcurrentHashMap<>();
    static {
        registerClass(Vector.class);
        registerClass(Location.class);
        registerClass(ItemStack.class);
        registerClass(Color.class);
        registerClass(PotionEffect.class);
        registerClass(FireworkEffect.class);
        registerClass(Pattern.class);
    }

    private ConfigurationSerialization() {
    }

    public static void registerClass(Class<? extends ConfigurationSerializable> clazz) {
        if (!clazz.isAnnotationPresent(DelegateDeserialization.class)) {
            registerClass(clazz, getAlias(clazz));
            registerClass(clazz, clazz.getName());
        }
    }

    public static void registerClass(Class<? extends ConfigurationSerializable> clazz, String alias) {
        ALIASES.put(alias, clazz);
    }

    public static String getAlias(Class<? extends ConfigurationSerializable> clazz) {
        DelegateDeserialization delegate = clazz.getAnnotation(DelegateDeserialization.class);
        if (delegate != null && delegate.value() != clazz) {
            return getAlias(delegate.value());
        }
        SerializableAs alias = clazz.getAnnotation(SerializableAs.class);
        return alias == null ? clazz.getName() : alias.value();
    }

    /** Creates the object that is described by the '==' key of the map */
    public static ConfigurationSerializable deserializeObject(Map<String, ?> args) {
        Object alias = args.get(SERIALIZED_TYPE_KEY);
        if (alias == null) {
            throw new IllegalArgumentException("Args doesn't contain type key ('" + SERIALIZED_TYPE_KEY + "')");
        }
        Class<? extends ConfigurationSerializable> type = ALIASES.get(alias.toString());
        if (type == null) {
            try {
                type = Class.forName(alias.toString()).asSubclass(ConfigurationSerializable.class);
            } catch (ClassNotFoundException | ClassCastException ex) {
                throw new IllegalArgumentException("Specified class does not exist ('" + alias + "')", ex);
            }
        }
        return deserializeObject(args, type);
    }

    public static ConfigurationSerializable deserializeObject(Map<String, ?> args, Class<? extends ConfigurationSerializable> clazz) {
        try {
            for (String name : new String[] {"deserialize", "valueOf"}) {
                Method method;
                try {
                    method = clazz.getMethod(name, Map.class);
                } catch (NoSuchMethodException ex) {
                    continue;
                }
                if (Modifier.isStatic(method.getModifiers()) && ConfigurationSerializable.class.isAssignableFrom(method.getReturnType())) {
                    return (ConfigurationSerializable) method.invoke(null, args);
                }
            }
            return clazz.getConstructor(Map.class).newInstance(args);
        } catch (InvocationTargetException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not deserialize " + clazz.getName(), ex.getCause());
            return null;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalArgumentException("Class can not be deserialized: " + clazz.getName(), ex);
        }
    }
}
