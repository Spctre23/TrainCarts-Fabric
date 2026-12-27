package org.bukkit.craftbukkit;

import java.nio.file.Files;
import java.util.UUID;

import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.storage.LevelResource;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/** Player that may not be online */
public class CraftOfflinePlayer implements OfflinePlayer {
    private final CraftServer server;
    private final UUID id;
    private final String name;

    public CraftOfflinePlayer(CraftServer server, UUID id, String name) {
        this.server = server;
        this.id = id;
        this.name = name;
    }

    @Override
    public String getName() {
        Player player = getPlayer();
        return player == null ? name : player.getName();
    }

    @Override
    public UUID getUniqueId() {
        return id;
    }

    @Override
    public boolean isOnline() {
        return getPlayer() != null;
    }

    @Override
    public boolean hasPlayedBefore() {
        return Files.exists(server.getServer().getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(id + ".dat"));
    }

    @Override
    public Player getPlayer() {
        return server.getPlayer(id);
    }

    @Override
    public boolean isOp() {
        return server.getServer().getPlayerList().isOp(new NameAndId(id, name == null ? "" : name));
    }

    @Override
    public void setOp(boolean value) {
        NameAndId profile = new NameAndId(id, name == null ? "" : name);
        if (value) {
            server.getServer().getPlayerList().op(profile);
        } else {
            server.getServer().getPlayerList().deop(profile);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof OfflinePlayer other && other.getUniqueId().equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "CraftOfflinePlayer[UUID=" + id + "]";
    }
}
