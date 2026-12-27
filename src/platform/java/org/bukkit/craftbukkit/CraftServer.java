package org.bukkit.craftbukkit;

import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.Map;
import java.util.Locale;
import java.util.LinkedHashSet;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Stream;

import com.bergerkiller.bukkit.tc.fabric.TrainCartsCommands;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.LevelResource;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.command.CraftCommandSender;
import org.bukkit.craftbukkit.command.CraftConsoleCommandSender;
import org.bukkit.craftbukkit.inventory.CraftInventoryCustom;
import org.bukkit.craftbukkit.scheduler.CraftScheduler;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.craftbukkit.util.LoggerBridge;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.SimpleServicesManager;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.plugin.messaging.StandardMessenger;

/** Bukkit view of the running Minecraft server */
public final class CraftServer implements Server {
    private final MinecraftServer console;
    private final Logger logger = LoggerBridge.create("TrainCarts-Fabric");
    private final SimplePluginManager pluginManager;
    private final ServicesManager servicesManager = new SimpleServicesManager();
    private final CraftScheduler scheduler = new CraftScheduler();
    private final Messenger messenger = new StandardMessenger();
    private final SimpleCommandMap commandMap;
    private final ConsoleCommandSender consoleSender;

    // Used by BKCommonLib. Includes the levels that are added and removed at runtime.
    private final Map<String, World> worlds = new AbstractMap<>() {
        @Override
        public Set<Entry<String, World>> entrySet() {
            Set<Entry<String, World>> entries = new LinkedHashSet<>();
            for (World world : getWorlds()) {
                entries.add(Map.entry(world.getName().toLowerCase(Locale.ENGLISH), world));
            }
            return entries;
        }
    };

    public static MinecraftServer getMinecraftServer() {
        return ((CraftServer) Bukkit.getServer()).getServer();
    }

    /** Gets the recipes. Mods add a getRecipes() with another return type, which BKCommonLib can't tell apart. */
    public static Collection<?> getRecipes() {
        return getMinecraftServer().getRecipeManager().getRecipes();
    }

    public CraftServer(MinecraftServer console) {
        this.console = console;
        this.commandMap = new SimpleCommandMap((label, command) -> TrainCartsCommands.register(console, label, command));
        this.pluginManager = new SimplePluginManager(this, commandMap);
        this.consoleSender = new CraftConsoleCommandSender(console);
    }

    public MinecraftServer getServer() {
        return console;
    }

    public PlayerList getHandle() {
        return console.getPlayerList();
    }

    public SimpleCommandMap getCommandMap() {
        return commandMap;
    }

    @Override
    public String getName() {
        return "Fabric";
    }

    @Override
    public String getVersion() {
        return FabricLoader.getInstance().getModContainer("fabricloader").orElseThrow().getMetadata().getVersion().getFriendlyString()
                + " (MC: " + SharedConstants.getCurrentVersion().id() + ")";
    }

    @Override
    public String getBukkitVersion() {
        return SharedConstants.getCurrentVersion().id() + "-R0.1-SNAPSHOT";
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public boolean isPrimaryThread() {
        return Thread.currentThread() == console.getRunningThread();
    }

    @Override
    public int getViewDistance() {
        return console.getPlayerList().getViewDistance();
    }

    @Override
    public boolean getOnlineMode() {
        return console.usesAuthentication();
    }

    @Override
    public File getWorldContainer() {
        Path root = console.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        return root.getParent().toFile();
    }

    @Override
    public List<World> getWorlds() {
        List<World> worlds = new ArrayList<>();
        worlds.add(CraftWorld.of(console.overworld()));
        for (ServerLevel level : console.getAllLevels()) {
            if (level != console.overworld()) {
                worlds.add(CraftWorld.of(level));
            }
        }
        return worlds;
    }

    /** Finds a world by its name, or by the id of its dimension */
    @Override
    public World getWorld(String name) {
        for (ServerLevel level : console.getAllLevels()) {
            if (CraftWorld.of(level).getName().equalsIgnoreCase(name)) {
                return CraftWorld.of(level);
            }
        }
        if (name.indexOf(':') != -1) {
            Identifier id = Identifier.tryParse(name);
            for (ServerLevel level : console.getAllLevels()) {
                if (level.dimension().identifier().equals(id)) {
                    return CraftWorld.of(level);
                }
            }
        }
        return null;
    }

    @Override
    public World getWorld(UUID uid) {
        for (ServerLevel level : console.getAllLevels()) {
            if (CraftWorld.of(level).getUID().equals(uid)) {
                return CraftWorld.of(level);
            }
        }
        return null;
    }

    @Override
    public Collection<? extends Player> getOnlinePlayers() {
        List<Player> players = new ArrayList<>();
        for (ServerPlayer player : console.getPlayerList().getPlayers()) {
            players.add((Player) CraftWorld.toBukkit(player));
        }
        return players;
    }

    /** Finds an online player whose name matches or otherwise starts with the name specified */
    @Override
    public Player getPlayer(String name) {
        ServerPlayer exact = console.getPlayerList().getPlayer(name);
        if (exact != null) {
            return (Player) CraftWorld.toBukkit(exact);
        }
        Player found = null;
        for (Player player : getOnlinePlayers()) {
            if (player.getName().regionMatches(true, 0, name, 0, name.length())
                    && (found == null || player.getName().length() < found.getName().length())) {
                found = player;
            }
        }
        return found;
    }

    @Override
    public Player getPlayer(UUID id) {
        PlayerList list = console.getPlayerList();
        return list == null ? null : (Player) CraftWorld.toBukkit(list.getPlayer(id));
    }

    @Override
    public OfflinePlayer getOfflinePlayer(String name) {
        ServerPlayer online = console.getPlayerList().getPlayer(name);
        if (online != null) {
            return (Player) CraftWorld.toBukkit(online);
        }
        Optional<NameAndId> profile = console.services().nameToIdCache().get(name);
        if (profile.isPresent()) {
            return new CraftOfflinePlayer(this, profile.get().id(), profile.get().name());
        }
        return new CraftOfflinePlayer(this, UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)), name);
    }

    @Override
    public OfflinePlayer getOfflinePlayer(UUID id) {
        Player online = getPlayer(id);
        if (online != null) {
            return online;
        }
        return new CraftOfflinePlayer(this, id, console.services().nameToIdCache().get(id).map(NameAndId::name).orElse(null));
    }

    @Override
    public OfflinePlayer[] getOfflinePlayers() {
        List<OfflinePlayer> players = new ArrayList<>();
        try (Stream<Path> files = Files.list(console.getWorldPath(LevelResource.PLAYER_DATA_DIR))) {
            files.map(file -> file.getFileName().toString()).filter(name -> name.endsWith(".dat")).forEach(name -> {
                try {
                    players.add(getOfflinePlayer(UUID.fromString(name.substring(0, name.length() - 4))));
                } catch (IllegalArgumentException ex) {
                    // Not a player file
                }
            });
        } catch (IOException ex) {
            // No player ever joined
        }
        return players.toArray(new OfflinePlayer[0]);
    }

    @Override
    public PluginManager getPluginManager() {
        return pluginManager;
    }

    @Override
    public ServicesManager getServicesManager() {
        return servicesManager;
    }

    @Override
    public CraftScheduler getScheduler() {
        return scheduler;
    }

    @Override
    public Messenger getMessenger() {
        return messenger;
    }

    @Override
    public ConsoleCommandSender getConsoleSender() {
        return consoleSender;
    }

    @Override
    public PluginCommand getPluginCommand(String name) {
        return commandMap.getCommand(name) instanceof PluginCommand command ? command : null;
    }

    @Override
    public boolean dispatchCommand(CommandSender sender, String commandLine) {
        boolean[] success = { false };
        console.getCommands().performPrefixedCommand(CraftCommandSender.getCommandSource(sender)
                .withCallback((successful, result) -> success[0] |= successful), commandLine);
        return success[0];
    }

    @Override
    public int broadcastMessage(String message) {
        console.getPlayerList().broadcastSystemMessage(CraftChatMessage.fromStringOrEmpty(message), false);
        return console.getPlayerCount();
    }

    @Override
    public Inventory createInventory(InventoryHolder owner, int size, String title) {
        if (size % 9 != 0 || size < 9 || size > 54) {
            throw new IllegalArgumentException("Size for custom inventory must be a multiple of 9 between 9 and 54 slots (got " + size + ")");
        }
        return new CraftInventoryCustom(owner, size, title);
    }

    @Override
    public String toString() {
        return "CraftServer{serverName=" + getName() + ",serverVersion=" + getVersion() + "}";
    }

    /** Called by BKCommonLib. New commands are sent to players at the end of the tick. */
    public void syncCommands() {
    }
}
