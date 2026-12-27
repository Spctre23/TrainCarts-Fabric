package org.bukkit.craftbukkit.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EntityType;

/** Finds the type of CraftEntity to use for an entity. Also works for subclasses, such as entities of other mods. */
public final class CraftEntityTypes {
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final ClassValue<Entry> BY_CLASS = new ClassValue<>() {
        @Override
        protected Entry computeValue(Class<?> type) {
            for (Entry entry : ENTRIES) {
                if (entry.type.isAssignableFrom(type)) {
                    return entry;
                }
            }
            throw new IllegalArgumentException("Not an entity: " + type);
        }
    };

    private record Entry(Class<?> type, BiFunction<CraftServer, net.minecraft.world.entity.Entity, CraftEntity> constructor) {
    }

    // Subclasses go before their superclass
    static {
        add(ServerPlayer.class, CraftPlayer::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartChest.class, CraftMinecart.Storage::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock.class, CraftMinecart.Command::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartFurnace.class, CraftMinecart.Powered::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartHopper.class, CraftMinecart.Hopper::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartSpawner.class, CraftMinecart.Spawner::new);
        add(net.minecraft.world.entity.vehicle.minecart.MinecartTNT.class, CraftMinecart.Explosive::new);
        add(net.minecraft.world.entity.vehicle.minecart.Minecart.class, CraftMinecart.Rideable::new);
        add(net.minecraft.world.entity.vehicle.minecart.AbstractMinecart.class, CraftMinecart::new);
        add(net.minecraft.world.entity.vehicle.boat.AbstractBoat.class, CraftBoat::new);
        add(net.minecraft.world.entity.item.ItemEntity.class, CraftItem::new);
        add(net.minecraft.world.entity.item.FallingBlockEntity.class, CraftFallingBlock::new);
        add(net.minecraft.world.entity.decoration.ItemFrame.class, CraftHanging.CraftItemFrame::new);
        add(net.minecraft.world.entity.decoration.HangingEntity.class, CraftHanging::new);
        add(net.minecraft.world.entity.projectile.arrow.AbstractArrow.class, CraftProjectile.CraftArrow::new);
        add(net.minecraft.world.entity.projectile.Projectile.class, CraftProjectile::new);
        add(net.minecraft.world.entity.decoration.ArmorStand.class, CraftArmorStand::new);
        add(net.minecraft.world.entity.ambient.Bat.class, CraftMob.Bat::new);
        add(net.minecraft.world.entity.monster.Blaze.class, CraftMob.Blaze::new);
        add(net.minecraft.world.entity.monster.spider.CaveSpider.class, CraftMob.CaveSpider::new);
        add(net.minecraft.world.entity.monster.spider.Spider.class, CraftMob.Spider::new);
        add(net.minecraft.world.entity.animal.chicken.Chicken.class, CraftMob.Chicken::new);
        add(net.minecraft.world.entity.animal.cow.MushroomCow.class, CraftMob.MushroomCow::new);
        add(net.minecraft.world.entity.animal.cow.Cow.class, CraftMob.Cow::new);
        add(net.minecraft.world.entity.monster.Creeper.class, CraftMob.Creeper::new);
        add(net.minecraft.world.entity.animal.dolphin.Dolphin.class, CraftMob.Dolphin::new);
        add(net.minecraft.world.entity.boss.enderdragon.EnderDragon.class, CraftMob.EnderDragon::new);
        add(net.minecraft.world.entity.monster.Enderman.class, CraftMob.Enderman::new);
        add(net.minecraft.world.entity.monster.Endermite.class, CraftMob.Endermite::new);
        add(net.minecraft.world.entity.animal.fish.AbstractFish.class, CraftMob.Fish::new);
        add(net.minecraft.world.entity.monster.Ghast.class, CraftMob.Ghast::new);
        add(net.minecraft.world.entity.animal.golem.AbstractGolem.class, CraftMob.Golem::new);
        add(net.minecraft.world.entity.monster.Guardian.class, CraftMob.Guardian::new);
        add(net.minecraft.world.entity.monster.cubemob.MagmaCube.class, CraftMob.MagmaCube::new);
        add(net.minecraft.world.entity.monster.cubemob.AbstractCubeMob.class, CraftMob.Slime::new);
        add(net.minecraft.world.entity.monster.Phantom.class, CraftMob.Phantom::new);
        add(net.minecraft.world.entity.animal.pig.Pig.class, CraftMob.Pig::new);
        add(net.minecraft.world.entity.monster.zombie.ZombifiedPiglin.class, CraftMob.PigZombie::new);
        add(net.minecraft.world.entity.monster.zombie.Zombie.class, CraftMob.Zombie::new);
        add(net.minecraft.world.entity.animal.rabbit.Rabbit.class, CraftMob.Rabbit::new);
        add(net.minecraft.world.entity.animal.sheep.Sheep.class, CraftMob.Sheep::new);
        add(net.minecraft.world.entity.monster.Silverfish.class, CraftMob.Silverfish::new);
        add(net.minecraft.world.entity.monster.skeleton.AbstractSkeleton.class, CraftMob.Skeleton::new);
        add(net.minecraft.world.entity.animal.squid.Squid.class, CraftMob.Squid::new);
        add(net.minecraft.world.entity.npc.villager.Villager.class, CraftMob.Villager::new);
        add(net.minecraft.world.entity.npc.villager.AbstractVillager.class, CraftMob.AbstractVillager::new);
        add(net.minecraft.world.entity.monster.Witch.class, CraftMob.Witch::new);
        add(net.minecraft.world.entity.boss.wither.WitherBoss.class, CraftMob.Wither::new);
        add(net.minecraft.world.entity.TamableAnimal.class, CraftMob.Tameable::new);
        add(net.minecraft.world.entity.animal.equine.AbstractHorse.class, CraftMob.Tameable::new);
        add(net.minecraft.world.entity.animal.Animal.class, CraftMob.Animals::new);
        add(net.minecraft.world.entity.monster.Monster.class, CraftMob.Monster::new);
        add(net.minecraft.world.entity.Mob.class, CraftMob::new);
        add(net.minecraft.world.entity.player.Player.class, CraftHumanEntity::new);
        add(net.minecraft.world.entity.LivingEntity.class, CraftLivingEntity::new);
        add(net.minecraft.world.entity.Entity.class, CraftEntity::new);
    }

    private CraftEntityTypes() {
    }

    private static void add(Class<?> type, BiFunction<CraftServer, net.minecraft.world.entity.Entity, CraftEntity> constructor) {
        ENTRIES.add(new Entry(type, constructor));
    }

    static CraftEntity create(CraftServer server, net.minecraft.world.entity.Entity entity) {
        return BY_CLASS.get(entity.getClass()).constructor.apply(server, entity);
    }

    /** Type of an entity, UNKNOWN when it is of another mod */
    public static EntityType getType(net.minecraft.world.entity.Entity entity) {
        return getType(entity.getType());
    }

    public static EntityType getType(net.minecraft.world.entity.EntityType<?> type) {
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        EntityType result = key.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? EntityType.fromName(key.getPath()) : null;
        return result == null ? EntityType.UNKNOWN : result;
    }
}
