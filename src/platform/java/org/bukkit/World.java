package org.bukkit;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.Metadatable;

public interface World extends Metadatable, Keyed {
    String getName();

    UUID getUID();

    Environment getEnvironment();

    int getMinHeight();

    int getMaxHeight();

    Block getBlockAt(int x, int y, int z);

    Block getBlockAt(Location location);

    Chunk getChunkAt(int x, int z);

    Chunk getChunkAt(Block block);

    Chunk[] getLoadedChunks();

    boolean isChunkLoaded(int x, int z);

    boolean unloadChunkRequest(int x, int z);

    List<Entity> getEntities();

    List<Player> getPlayers();

    Collection<Entity> getNearbyEntities(Location location, double x, double y, double z);

    Item dropItem(Location location, ItemStack item);

    Item dropItemNaturally(Location location, ItemStack item);

    boolean hasStorm();

    void setStorm(boolean hasStorm);

    int getWeatherDuration();

    void setWeatherDuration(int duration);

    boolean isThundering();

    void setThundering(boolean thundering);

    int getThunderDuration();

    void setThunderDuration(int duration);

    int getClearWeatherDuration();

    void setClearWeatherDuration(int duration);

    WorldBorder getWorldBorder();

    void playEffect(Location location, Effect effect, int data);

    <T> void playEffect(Location location, Effect effect, T data);

    void playSound(Location location, Sound sound, float volume, float pitch);

    void playSound(Location location, String sound, SoundCategory category, float volume, float pitch);

    void spawnParticle(Particle particle, Location location, int count);

    Set<FeatureFlag> getFeatureFlags();

    enum Environment {
        NORMAL(0), NETHER(-1), THE_END(1), CUSTOM(-999);

        private final int id;

        Environment(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public static Environment getEnvironment(int id) {
            for (Environment environment : values()) {
                if (environment.id == id) {
                    return environment;
                }
            }
            return null;
        }
    }
}
