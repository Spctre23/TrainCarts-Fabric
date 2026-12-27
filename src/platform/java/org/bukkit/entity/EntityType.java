package org.bukkit.entity;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.minecart.CommandMinecart;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.entity.minecart.HopperMinecart;
import org.bukkit.entity.minecart.PoweredMinecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.minecart.SpawnerMinecart;
import org.bukkit.entity.minecart.StorageMinecart;

// Constants are generated from the registries of Minecraft 26.3
public enum EntityType implements Keyed {
    ACACIA_BOAT("acacia_boat", Boat.class),
    ACACIA_CHEST_BOAT("acacia_chest_boat", Boat.class),
    ALLAY("allay", Mob.class),
    AREA_EFFECT_CLOUD("area_effect_cloud", Entity.class),
    ARMADILLO("armadillo", Animals.class),
    ARMOR_STAND("armor_stand", LivingEntity.class),
    ARROW("arrow", Arrow.class),
    AXOLOTL("axolotl", Animals.class),
    BAMBOO_CHEST_RAFT("bamboo_chest_raft", Boat.class),
    BAMBOO_RAFT("bamboo_raft", Boat.class),
    BAT("bat", Bat.class),
    BEE("bee", Animals.class),
    BIRCH_BOAT("birch_boat", Boat.class),
    BIRCH_CHEST_BOAT("birch_chest_boat", Boat.class),
    BLAZE("blaze", Blaze.class),
    BLOCK_DISPLAY("block_display", Entity.class),
    BOGGED("bogged", Skeleton.class),
    BREEZE("breeze", Monster.class),
    BREEZE_WIND_CHARGE("breeze_wind_charge", Projectile.class),
    CAMEL("camel", Tameable.class),
    CAMEL_HUSK("camel_husk", Tameable.class),
    CAT("cat", Tameable.class),
    CAVE_SPIDER("cave_spider", CaveSpider.class),
    CHERRY_BOAT("cherry_boat", Boat.class),
    CHERRY_CHEST_BOAT("cherry_chest_boat", Boat.class),
    CHEST_MINECART("chest_minecart", StorageMinecart.class),
    CHICKEN("chicken", Chicken.class),
    COD("cod", Fish.class),
    COPPER_GOLEM("copper_golem", Golem.class),
    COMMAND_BLOCK_MINECART("command_block_minecart", CommandMinecart.class),
    COW("cow", Cow.class),
    CREAKING("creaking", Monster.class),
    CREEPER("creeper", Creeper.class),
    CUSHION("cushion", Entity.class),
    DARK_OAK_BOAT("dark_oak_boat", Boat.class),
    DARK_OAK_CHEST_BOAT("dark_oak_chest_boat", Boat.class),
    DOLPHIN("dolphin", Dolphin.class),
    DONKEY("donkey", Tameable.class),
    DRAGON_FIREBALL("dragon_fireball", Projectile.class),
    DROWNED("drowned", Zombie.class),
    EGG("egg", Projectile.class),
    ELDER_GUARDIAN("elder_guardian", Guardian.class),
    ENDERMAN("enderman", Enderman.class),
    ENDERMITE("endermite", Endermite.class),
    ENDER_DRAGON("ender_dragon", EnderDragon.class),
    ENDER_PEARL("ender_pearl", Projectile.class),
    END_CRYSTAL("end_crystal", Entity.class),
    EVOKER("evoker", Monster.class),
    EVOKER_FANGS("evoker_fangs", Entity.class),
    EXPERIENCE_BOTTLE("experience_bottle", Projectile.class),
    EXPERIENCE_ORB("experience_orb", Entity.class),
    EYE_OF_ENDER("eye_of_ender", Entity.class),
    FALLING_BLOCK("falling_block", FallingBlock.class),
    FIREBALL("fireball", Projectile.class),
    FIREWORK_ROCKET("firework_rocket", Projectile.class),
    FOX("fox", Animals.class),
    FROG("frog", Animals.class),
    FURNACE_MINECART("furnace_minecart", PoweredMinecart.class),
    GHAST("ghast", Ghast.class),
    HAPPY_GHAST("happy_ghast", Animals.class),
    GIANT("giant", Monster.class),
    GLOW_ITEM_FRAME("glow_item_frame", ItemFrame.class),
    GLOW_SQUID("glow_squid", Squid.class),
    GOAT("goat", Animals.class),
    GUARDIAN("guardian", Guardian.class),
    HOGLIN("hoglin", Animals.class),
    HOPPER_MINECART("hopper_minecart", HopperMinecart.class),
    HORSE("horse", Tameable.class),
    HUSK("husk", Zombie.class),
    ILLUSIONER("illusioner", Monster.class),
    INTERACTION("interaction", Entity.class),
    IRON_GOLEM("iron_golem", Golem.class),
    ITEM("item", Item.class),
    ITEM_DISPLAY("item_display", Entity.class),
    ITEM_FRAME("item_frame", ItemFrame.class),
    JUNGLE_BOAT("jungle_boat", Boat.class),
    JUNGLE_CHEST_BOAT("jungle_chest_boat", Boat.class),
    LEASH_KNOT("leash_knot", Entity.class),
    LIGHTNING_BOLT("lightning_bolt", Entity.class),
    LLAMA("llama", Tameable.class),
    LLAMA_SPIT("llama_spit", Projectile.class),
    MAGMA_CUBE("magma_cube", MagmaCube.class),
    MANGROVE_BOAT("mangrove_boat", Boat.class),
    MANGROVE_CHEST_BOAT("mangrove_chest_boat", Boat.class),
    MANNEQUIN("mannequin", LivingEntity.class),
    MARKER("marker", Entity.class),
    MINECART("minecart", RideableMinecart.class),
    MOOSHROOM("mooshroom", MushroomCow.class),
    MULE("mule", Tameable.class),
    NAUTILUS("nautilus", Tameable.class),
    OAK_BOAT("oak_boat", Boat.class),
    OAK_CHEST_BOAT("oak_chest_boat", Boat.class),
    OCELOT("ocelot", Animals.class),
    OMINOUS_ITEM_SPAWNER("ominous_item_spawner", Entity.class),
    PAINTING("painting", Hanging.class),
    PALE_OAK_BOAT("pale_oak_boat", Boat.class),
    PALE_OAK_CHEST_BOAT("pale_oak_chest_boat", Boat.class),
    PANDA("panda", Animals.class),
    PARCHED("parched", Skeleton.class),
    PARROT("parrot", Tameable.class),
    PHANTOM("phantom", Phantom.class),
    PIG("pig", Pig.class),
    PIGLIN("piglin", Monster.class),
    PIGLIN_BRUTE("piglin_brute", Monster.class),
    PILLAGER("pillager", Monster.class),
    POLAR_BEAR("polar_bear", Animals.class),
    POPLAR_BOAT("poplar_boat", Boat.class),
    POPLAR_CHEST_BOAT("poplar_chest_boat", Boat.class),
    SPLASH_POTION("splash_potion", Projectile.class),
    LINGERING_POTION("lingering_potion", Projectile.class),
    PUFFERFISH("pufferfish", Fish.class),
    RABBIT("rabbit", Rabbit.class),
    RAVAGER("ravager", Monster.class),
    SALMON("salmon", Fish.class),
    SHEEP("sheep", Sheep.class),
    SHULKER("shulker", Golem.class),
    SHULKER_BULLET("shulker_bullet", Projectile.class),
    SILVERFISH("silverfish", Silverfish.class),
    SKELETON("skeleton", Skeleton.class),
    SKELETON_HORSE("skeleton_horse", Tameable.class),
    SLIME("slime", Slime.class),
    SMALL_FIREBALL("small_fireball", Projectile.class),
    SNIFFER("sniffer", Animals.class),
    SNOWBALL("snowball", Projectile.class),
    SNOW_GOLEM("snow_golem", Golem.class),
    SPAWNER_MINECART("spawner_minecart", SpawnerMinecart.class),
    SPECTRAL_ARROW("spectral_arrow", Arrow.class),
    SPIDER("spider", Spider.class),
    SPRUCE_BOAT("spruce_boat", Boat.class),
    SPRUCE_CHEST_BOAT("spruce_chest_boat", Boat.class),
    SQUID("squid", Squid.class),
    STRAY("stray", Skeleton.class),
    STRIDER("strider", Animals.class),
    SULFUR_CUBE("sulfur_cube", Slime.class),
    TADPOLE("tadpole", Fish.class),
    TEXT_DISPLAY("text_display", Entity.class),
    TNT("tnt", Entity.class),
    TNT_MINECART("tnt_minecart", ExplosiveMinecart.class),
    TRADER_LLAMA("trader_llama", Tameable.class),
    TRIDENT("trident", Arrow.class),
    TROPICAL_FISH("tropical_fish", Fish.class),
    TURTLE("turtle", Animals.class),
    VEX("vex", Monster.class),
    VILLAGER("villager", Villager.class),
    VINDICATOR("vindicator", Monster.class),
    WANDERING_TRADER("wandering_trader", AbstractVillager.class),
    WARDEN("warden", Monster.class),
    WIND_CHARGE("wind_charge", Projectile.class),
    WITCH("witch", Witch.class),
    WITHER("wither", Wither.class),
    WITHER_SKELETON("wither_skeleton", Skeleton.class),
    WITHER_SKULL("wither_skull", Projectile.class),
    WOLF("wolf", Tameable.class),
    ZOGLIN("zoglin", Monster.class),
    ZOMBIE("zombie", Zombie.class),
    ZOMBIE_HORSE("zombie_horse", Tameable.class),
    ZOMBIE_NAUTILUS("zombie_nautilus", Tameable.class),
    ZOMBIE_VILLAGER("zombie_villager", Zombie.class),
    ZOMBIFIED_PIGLIN("zombified_piglin", PigZombie.class),
    PLAYER("player", Player.class),
    FISHING_BOBBER("fishing_bobber", Projectile.class),
    UNKNOWN(null, null);

    // Names that were used before Minecraft 1.20.5 / 1.21.2
    public static final EntityType DROPPED_ITEM = ITEM;
    public static final EntityType MINECART_CHEST = CHEST_MINECART;
    public static final EntityType MINECART_FURNACE = FURNACE_MINECART;
    public static final EntityType MINECART_TNT = TNT_MINECART;
    public static final EntityType MINECART_HOPPER = HOPPER_MINECART;
    public static final EntityType MINECART_MOB_SPAWNER = SPAWNER_MINECART;
    public static final EntityType MINECART_COMMAND = COMMAND_BLOCK_MINECART;
    public static final EntityType FISHING_HOOK = FISHING_BOBBER;
    public static final EntityType LIGHTNING = LIGHTNING_BOLT;
    public static final EntityType BOAT = OAK_BOAT;

    private static final Map<String, EntityType> BY_NAME = new HashMap<>();
    static {
        for (EntityType type : values()) {
            BY_NAME.put(type.name, type);
        }
    }

    private final String name;
    private final Class<? extends Entity> entityClass;

    EntityType(String name, Class<? extends Entity> entityClass) {
        this.name = name;
        this.entityClass = entityClass;
    }

    /** Name of the entity type as used by Minecraft, without namespace. Is null for UNKNOWN. */
    public String getName() {
        return name;
    }

    @Override
    public NamespacedKey getKey() {
        if (name == null) {
            throw new IllegalArgumentException("EntityType doesn't have key! Is it UNKNOWN?");
        }
        return NamespacedKey.minecraft(name);
    }

    public Class<? extends Entity> getEntityClass() {
        return entityClass;
    }

    public boolean isAlive() {
        return entityClass != null && LivingEntity.class.isAssignableFrom(entityClass);
    }

    public static EntityType fromName(String name) {
        return name == null ? null : BY_NAME.get(name.toLowerCase(java.util.Locale.ROOT));
    }
}
