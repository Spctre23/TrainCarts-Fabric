package org.bukkit.craftbukkit;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;

import com.bergerkiller.bukkit.tc.fabric.bridge.EntityBridge;
import com.bergerkiller.bukkit.tc.fabric.bridge.LevelBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Effect;
import org.bukkit.FeatureFlag;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Level of the server. The three dimensions of Minecraft are named the way Bukkit does it: the name
 * of the main world folder, with _nether and _the_end behind it. Other dimensions are named after their id.
 */
public class CraftWorld implements World {
    private final ServerLevel world;
    private final String name;
    private final UUID uid;

    public CraftWorld(ServerLevel world) {
        this.world = world;
        this.name = createName(world);
        this.uid = loadUID(getDimensionFolder(world));
    }

    public static CraftWorld of(net.minecraft.world.level.Level level) {
        return ((LevelBridge) level).getWorld();
    }

    public static CraftEntity toBukkit(net.minecraft.world.entity.Entity entity) {
        return entity == null ? null : ((EntityBridge) entity).getBukkitEntity();
    }

    private static String createName(ServerLevel level) {
        ResourceKey<net.minecraft.world.level.Level> dimension = level.dimension();
        String levelName = level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName().toString();
        if (dimension == net.minecraft.world.level.Level.OVERWORLD) {
            return levelName;
        } else if (dimension == net.minecraft.world.level.Level.NETHER) {
            return levelName + "_nether";
        } else if (dimension == net.minecraft.world.level.Level.END) {
            return levelName + "_the_end";
        } else {
            Identifier id = dimension.identifier();
            return (id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ? "" : id.getNamespace() + "_") + id.getPath().replace('/', '_');
        }
    }

    /** Folder that stores the regions of a dimension */
    public static Path getDimensionFolder(ServerLevel level) {
        return DimensionType.getStorageFolder(level.dimension(), level.getServer().getWorldPath(LevelResource.ROOT));
    }

    /** Reads the unique id of the world. Generates and saves one if it has none. */
    private static UUID loadUID(Path folder) {
        Path file = folder.resolve("uid.dat");
        try {
            if (Files.exists(file)) {
                ByteBuffer data = ByteBuffer.wrap(Files.readAllBytes(file));
                if (data.remaining() >= 16) {
                    return new UUID(data.getLong(), data.getLong());
                }
            }
            UUID uid = UUID.randomUUID();
            Files.createDirectories(folder);
            Files.write(file, ByteBuffer.allocate(16).putLong(uid.getMostSignificantBits()).putLong(uid.getLeastSignificantBits()).array());
            return uid;
        } catch (IOException ex) {
            Bukkit.getServer().getLogger().log(Level.SEVERE, "Failed to load or save world id " + file
                    + ". Trains in this world might not be restored after a restart", ex);
            return UUID.nameUUIDFromBytes(folder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    public ServerLevel getHandle() {
        return world;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UUID getUID() {
        return uid;
    }

    @Override
    public NamespacedKey getKey() {
        return CraftNamespacedKey.fromMinecraft(world.dimension().identifier());
    }

    @Override
    public Environment getEnvironment() {
        ResourceKey<net.minecraft.world.level.Level> dimension = world.dimension();
        if (dimension == net.minecraft.world.level.Level.OVERWORLD) {
            return Environment.NORMAL;
        } else if (dimension == net.minecraft.world.level.Level.NETHER) {
            return Environment.NETHER;
        } else if (dimension == net.minecraft.world.level.Level.END) {
            return Environment.THE_END;
        } else {
            return Environment.CUSTOM;
        }
    }

    @Override
    public int getMinHeight() {
        return world.getMinY();
    }

    @Override
    public int getMaxHeight() {
        return world.getMaxY() + 1;
    }

    @Override
    public Block getBlockAt(int x, int y, int z) {
        return new CraftBlock(world, new BlockPos(x, y, z));
    }

    @Override
    public Block getBlockAt(Location location) {
        return getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    @Override
    public Chunk getChunkAt(int x, int z) {
        world.getChunk(x, z);
        return new CraftChunk(world, x, z);
    }

    @Override
    public Chunk getChunkAt(Block block) {
        return getChunkAt(block.getX() >> 4, block.getZ() >> 4);
    }

    @Override
    public Chunk[] getLoadedChunks() {
        List<Chunk> chunks = new ArrayList<>();
        for (net.minecraft.server.level.ChunkHolder holder : world.getChunkSource().chunkMap.visibleChunkMap.values()) {
            LevelChunk chunk = world.getChunkSource().getChunkNow(holder.getPos().x(), holder.getPos().z());
            if (chunk != null) {
                chunks.add(new CraftChunk(chunk));
            }
        }
        return chunks.toArray(new Chunk[0]);
    }

    @Override
    public boolean isChunkLoaded(int x, int z) {
        return world.getChunkSource().getChunkNow(x, z) != null;
    }

    @Override
    public boolean unloadChunkRequest(int x, int z) {
        return true; // Minecraft unloads chunks by itself once nothing keeps them loaded
    }

    @Override
    public List<Entity> getEntities() {
        List<Entity> entities = new ArrayList<>();
        for (net.minecraft.world.entity.Entity entity : world.getAllEntities()) {
            entities.add(toBukkit(entity));
        }
        return entities;
    }

    @Override
    public List<Player> getPlayers() {
        List<Player> players = new ArrayList<>(world.players().size());
        for (net.minecraft.server.level.ServerPlayer player : world.players()) {
            players.add((Player) toBukkit(player));
        }
        return players;
    }

    @Override
    public Collection<Entity> getNearbyEntities(Location location, double x, double y, double z) {
        return getEntities(null, new AABB(location.getX() - x, location.getY() - y, location.getZ() - z,
                location.getX() + x, location.getY() + y, location.getZ() + z));
    }

    /** Finds the entities inside a bounding box */
    public List<Entity> getEntities(net.minecraft.world.entity.Entity except, AABB area) {
        List<Entity> entities = new ArrayList<>();
        for (net.minecraft.world.entity.Entity entity : world.getEntities(except, area, e -> true)) {
            entities.add(toBukkit(entity));
        }
        return entities;
    }

    @Override
    public Item dropItem(Location location, ItemStack item) {
        ItemEntity entity = new ItemEntity(world, location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(item));
        entity.setDefaultPickUpDelay();
        world.addFreshEntity(entity);
        return (Item) toBukkit(entity);
    }

    @Override
    public Item dropItemNaturally(Location location, ItemStack item) {
        Location offset = location.clone();
        offset.add(world.getRandom().nextFloat() * 0.5 + 0.25, world.getRandom().nextFloat() * 0.5 + 0.25, world.getRandom().nextFloat() * 0.5 + 0.25);
        return dropItem(offset, item);
    }

    @Override
    public boolean hasStorm() {
        return world.getWeatherData().isRaining();
    }

    @Override
    public void setStorm(boolean hasStorm) {
        world.getWeatherData().setRaining(hasStorm);
        setWeatherDuration(0);
        setClearWeatherDuration(0);
    }

    @Override
    public int getWeatherDuration() {
        return world.getWeatherData().getRainTime();
    }

    @Override
    public void setWeatherDuration(int duration) {
        world.getWeatherData().setRainTime(duration);
    }

    @Override
    public boolean isThundering() {
        return world.getWeatherData().isThundering();
    }

    @Override
    public void setThundering(boolean thundering) {
        world.getWeatherData().setThundering(thundering);
        setThunderDuration(0);
        setClearWeatherDuration(0);
    }

    @Override
    public int getThunderDuration() {
        return world.getWeatherData().getThunderTime();
    }

    @Override
    public void setThunderDuration(int duration) {
        world.getWeatherData().setThunderTime(duration);
    }

    @Override
    public int getClearWeatherDuration() {
        return world.getWeatherData().getClearWeatherTime();
    }

    @Override
    public void setClearWeatherDuration(int duration) {
        world.getWeatherData().setClearWeatherTime(duration);
    }

    @Override
    public WorldBorder getWorldBorder() {
        return new CraftWorldBorder(world);
    }

    @Override
    public void playEffect(Location location, Effect effect, int data) {
        BlockPos pos = new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        world.getServer().getPlayerList().broadcast(null, pos.getX(), pos.getY(), pos.getZ(), 64.0, world.dimension(),
                new ClientboundLevelEventPacket(effect.getId(), pos, data, false));
    }

    @Override
    public <T> void playEffect(Location location, Effect effect, T data) {
        playEffect(location, effect, CraftEffect.getDataValue(effect, data));
    }

    @Override
    public void playSound(Location location, Sound sound, float volume, float pitch) {
        world.playSound(null, location.getX(), location.getY(), location.getZ(), CraftSound.bukkitToMinecraft(sound), SoundSource.MASTER, volume, pitch);
    }

    @Override
    public void playSound(Location location, String sound, SoundCategory category, float volume, float pitch) {
        Identifier id = Identifier.tryParse(sound);
        if (id != null) {
            Holder<SoundEvent> holder = Holder.direct(SoundEvent.createVariableRangeEvent(id));
            world.playSeededSound(null, location.getX(), location.getY(), location.getZ(), holder, SoundSource.valueOf(category.name()),
                    volume, pitch, world.getRandom().nextLong());
        }
    }

    @Override
    public void spawnParticle(Particle particle, Location location, int count) {
        ParticleOptions options = CraftParticle.createParticleParam(particle);
        if (options == null) {
            throw new IllegalArgumentException("Particle " + particle + " requires additional data");
        }
        world.sendParticles(options, location.getX(), location.getY(), location.getZ(), count, 0.0, 0.0, 0.0, 1.0);
    }

    @Override
    public Set<FeatureFlag> getFeatureFlags() {
        return net.minecraft.world.flag.FeatureFlags.REGISTRY.toNames(world.enabledFeatures()).stream()
                .map(CraftFeatureFlag::new).collect(Collectors.toSet());
    }

    private record CraftFeatureFlag(Identifier id) implements FeatureFlag {
        @Override
        public NamespacedKey getKey() {
            return CraftNamespacedKey.fromMinecraft(id);
        }
    }

    @Override
    public Object getMetadataKey() {
        return uid;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftWorld other && other.uid.equals(uid);
    }

    @Override
    public int hashCode() {
        return uid.hashCode();
    }

    @Override
    public String toString() {
        return "CraftWorld{name=" + name + "}";
    }

    /** Does nothing: Minecraft no longer has spawn chunks */
    public void setKeepSpawnInMemory(boolean keepLoaded) {
    }
}
