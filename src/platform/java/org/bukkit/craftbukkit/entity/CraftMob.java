package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Mob;

/** Mobs. The nested types only exist to implement the interface of the type of mob. */
public class CraftMob extends CraftLivingEntity implements Mob {

    public CraftMob(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    public static class AbstractVillager extends CraftMob implements org.bukkit.entity.AbstractVillager {
        public AbstractVillager(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Animals extends CraftMob implements org.bukkit.entity.Animals {
        public Animals(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Bat extends CraftMob implements org.bukkit.entity.Bat {
        public Bat(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Blaze extends CraftMob implements org.bukkit.entity.Blaze {
        public Blaze(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class CaveSpider extends CraftMob implements org.bukkit.entity.CaveSpider {
        public CaveSpider(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Chicken extends CraftMob implements org.bukkit.entity.Chicken {
        public Chicken(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Cow extends CraftMob implements org.bukkit.entity.Cow {
        public Cow(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Creeper extends CraftMob implements org.bukkit.entity.Creeper {
        public Creeper(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Dolphin extends CraftMob implements org.bukkit.entity.Dolphin {
        public Dolphin(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class EnderDragon extends CraftMob implements org.bukkit.entity.EnderDragon {
        public EnderDragon(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Enderman extends CraftMob implements org.bukkit.entity.Enderman {
        public Enderman(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Endermite extends CraftMob implements org.bukkit.entity.Endermite {
        public Endermite(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Fish extends CraftMob implements org.bukkit.entity.Fish {
        public Fish(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Ghast extends CraftMob implements org.bukkit.entity.Ghast {
        public Ghast(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Golem extends CraftMob implements org.bukkit.entity.Golem {
        public Golem(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Guardian extends CraftMob implements org.bukkit.entity.Guardian {
        public Guardian(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class MagmaCube extends CraftMob implements org.bukkit.entity.MagmaCube {
        public MagmaCube(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Monster extends CraftMob implements org.bukkit.entity.Monster {
        public Monster(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class MushroomCow extends CraftMob implements org.bukkit.entity.MushroomCow {
        public MushroomCow(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Phantom extends CraftMob implements org.bukkit.entity.Phantom {
        public Phantom(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Pig extends CraftMob implements org.bukkit.entity.Pig {
        public Pig(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class PigZombie extends CraftMob implements org.bukkit.entity.PigZombie {
        public PigZombie(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Sheep extends CraftMob implements org.bukkit.entity.Sheep {
        public Sheep(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Silverfish extends CraftMob implements org.bukkit.entity.Silverfish {
        public Silverfish(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Skeleton extends CraftMob implements org.bukkit.entity.Skeleton {
        public Skeleton(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Slime extends CraftMob implements org.bukkit.entity.Slime {
        public Slime(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Spider extends CraftMob implements org.bukkit.entity.Spider {
        public Spider(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Squid extends CraftMob implements org.bukkit.entity.Squid {
        public Squid(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Villager extends CraftMob implements org.bukkit.entity.Villager {
        public Villager(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Witch extends CraftMob implements org.bukkit.entity.Witch {
        public Witch(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Wither extends CraftMob implements org.bukkit.entity.Wither {
        public Wither(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Zombie extends CraftMob implements org.bukkit.entity.Zombie {
        public Zombie(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }

    public static class Tameable extends CraftMob implements org.bukkit.entity.Tameable {
        public Tameable(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }

        @Override
        public boolean isTamed() {
            return entity instanceof AbstractHorse horse ? horse.isTamed() : entity instanceof TamableAnimal animal && animal.isTame();
        }
    }

    public static class Rabbit extends CraftMob implements org.bukkit.entity.Rabbit {
        public Rabbit(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }

        @Override
        public Type getRabbitType() {
            return switch (((net.minecraft.world.entity.animal.rabbit.Rabbit) entity).getVariant()) {
                case BROWN -> Type.BROWN;
                case WHITE -> Type.WHITE;
                case BLACK -> Type.BLACK;
                case WHITE_SPLOTCHED -> Type.BLACK_AND_WHITE;
                case GOLD -> Type.GOLD;
                case SALT -> Type.SALT_AND_PEPPER;
                case EVIL -> Type.THE_KILLER_BUNNY;
            };
        }
    }
}
