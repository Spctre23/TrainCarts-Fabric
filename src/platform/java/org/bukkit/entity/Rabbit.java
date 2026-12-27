package org.bukkit.entity;

public interface Rabbit extends Animals {
    Type getRabbitType();

    enum Type {
        BROWN, WHITE, BLACK, BLACK_AND_WHITE, GOLD, SALT_AND_PEPPER, THE_KILLER_BUNNY
    }
}
