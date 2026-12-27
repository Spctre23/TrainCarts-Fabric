package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Boat;

public class CraftBoat extends CraftEntity implements Boat {

    public CraftBoat(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }
}
