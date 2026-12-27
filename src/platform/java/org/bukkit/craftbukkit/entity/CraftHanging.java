package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Hanging;

public class CraftHanging extends CraftEntity implements Hanging {

    public CraftHanging(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    public static class CraftItemFrame extends CraftHanging implements org.bukkit.entity.ItemFrame {
        public CraftItemFrame(CraftServer server, net.minecraft.world.entity.Entity entity) {
            super(server, entity);
        }
    }
}
