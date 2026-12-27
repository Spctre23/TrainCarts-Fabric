package org.bukkit.potion;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;

// Constants are generated from the registries of Minecraft 26.3
public final class PotionEffectType implements Keyed {
    private static final Map<Integer, PotionEffectType> BY_ID = new HashMap<>();
    private static final Map<NamespacedKey, PotionEffectType> BY_KEY = new HashMap<>();

    public static final PotionEffectType SPEED = new PotionEffectType(1, "speed");
    public static final PotionEffectType SLOWNESS = new PotionEffectType(2, "slowness");
    public static final PotionEffectType HASTE = new PotionEffectType(3, "haste");
    public static final PotionEffectType MINING_FATIGUE = new PotionEffectType(4, "mining_fatigue");
    public static final PotionEffectType STRENGTH = new PotionEffectType(5, "strength");
    public static final PotionEffectType INSTANT_HEALTH = new PotionEffectType(6, "instant_health");
    public static final PotionEffectType INSTANT_DAMAGE = new PotionEffectType(7, "instant_damage");
    public static final PotionEffectType JUMP_BOOST = new PotionEffectType(8, "jump_boost");
    public static final PotionEffectType NAUSEA = new PotionEffectType(9, "nausea");
    public static final PotionEffectType REGENERATION = new PotionEffectType(10, "regeneration");
    public static final PotionEffectType RESISTANCE = new PotionEffectType(11, "resistance");
    public static final PotionEffectType FIRE_RESISTANCE = new PotionEffectType(12, "fire_resistance");
    public static final PotionEffectType WATER_BREATHING = new PotionEffectType(13, "water_breathing");
    public static final PotionEffectType INVISIBILITY = new PotionEffectType(14, "invisibility");
    public static final PotionEffectType BLINDNESS = new PotionEffectType(15, "blindness");
    public static final PotionEffectType NIGHT_VISION = new PotionEffectType(16, "night_vision");
    public static final PotionEffectType HUNGER = new PotionEffectType(17, "hunger");
    public static final PotionEffectType WEAKNESS = new PotionEffectType(18, "weakness");
    public static final PotionEffectType POISON = new PotionEffectType(19, "poison");
    public static final PotionEffectType WITHER = new PotionEffectType(20, "wither");
    public static final PotionEffectType HEALTH_BOOST = new PotionEffectType(21, "health_boost");
    public static final PotionEffectType ABSORPTION = new PotionEffectType(22, "absorption");
    public static final PotionEffectType SATURATION = new PotionEffectType(23, "saturation");
    public static final PotionEffectType GLOWING = new PotionEffectType(24, "glowing");
    public static final PotionEffectType LEVITATION = new PotionEffectType(25, "levitation");
    public static final PotionEffectType LUCK = new PotionEffectType(26, "luck");
    public static final PotionEffectType UNLUCK = new PotionEffectType(27, "unluck");
    public static final PotionEffectType SLOW_FALLING = new PotionEffectType(28, "slow_falling");
    public static final PotionEffectType CONDUIT_POWER = new PotionEffectType(29, "conduit_power");
    public static final PotionEffectType DOLPHINS_GRACE = new PotionEffectType(30, "dolphins_grace");
    public static final PotionEffectType BAD_OMEN = new PotionEffectType(31, "bad_omen");
    public static final PotionEffectType HERO_OF_THE_VILLAGE = new PotionEffectType(32, "hero_of_the_village");
    public static final PotionEffectType DARKNESS = new PotionEffectType(33, "darkness");
    public static final PotionEffectType TRIAL_OMEN = new PotionEffectType(34, "trial_omen");
    public static final PotionEffectType RAID_OMEN = new PotionEffectType(35, "raid_omen");
    public static final PotionEffectType WIND_CHARGED = new PotionEffectType(36, "wind_charged");
    public static final PotionEffectType WEAVING = new PotionEffectType(37, "weaving");
    public static final PotionEffectType OOZING = new PotionEffectType(38, "oozing");
    public static final PotionEffectType INFESTED = new PotionEffectType(39, "infested");
    public static final PotionEffectType BREATH_OF_THE_NAUTILUS = new PotionEffectType(40, "breath_of_the_nautilus");

    private final int id;
    private final NamespacedKey key;

    private PotionEffectType(int id, String key) {
        this.id = id;
        this.key = NamespacedKey.minecraft(key);
        BY_ID.put(id, this);
        BY_KEY.put(this.key, this);
    }

    public int getId() {
        return id;
    }

    @Override
    public NamespacedKey getKey() {
        return key;
    }

    public String getName() {
        return key.getKey().toUpperCase(Locale.ROOT);
    }

    public static PotionEffectType getById(int id) {
        return BY_ID.get(id);
    }

    public static PotionEffectType getByKey(NamespacedKey key) {
        return BY_KEY.get(key);
    }

    @Override
    public String toString() {
        return "PotionEffectType[" + id + ", " + key + "]";
    }
}
