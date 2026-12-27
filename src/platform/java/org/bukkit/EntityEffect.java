package org.bukkit;

/** Entity status effects, sent to all players that can see the entity */
public enum EntityEffect {
    ARROW_PARTICLES(0), RABBIT_JUMP(1), HURT(2), DEATH(3), WOLF_SMOKE(6), WOLF_HEARTS(7), WOLF_SHAKE(8), SHEEP_EAT(10),
    IRON_GOLEM_ROSE(11), VILLAGER_HEART(12), VILLAGER_ANGRY(13), VILLAGER_HAPPY(14), WITCH_MAGIC(15), ZOMBIE_TRANSFORM(16),
    FIREWORK_EXPLODE(17), LOVE_HEARTS(18), TOTEM_RESURRECT(35);

    private final byte data;

    EntityEffect(int data) {
        this.data = (byte) data;
    }

    public byte getData() {
        return data;
    }
}
