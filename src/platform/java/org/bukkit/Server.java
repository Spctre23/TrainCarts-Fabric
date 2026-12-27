package org.bukkit;

import java.io.File;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.scheduler.BukkitScheduler;

public interface Server {
    String getName();

    String getVersion();

    String getBukkitVersion();

    Logger getLogger();

    boolean isPrimaryThread();

    int getViewDistance();

    boolean getOnlineMode();

    File getWorldContainer();

    List<World> getWorlds();

    World getWorld(String name);

    World getWorld(UUID uid);

    Collection<? extends Player> getOnlinePlayers();

    Player getPlayer(String name);

    Player getPlayer(UUID id);

    OfflinePlayer getOfflinePlayer(String name);

    OfflinePlayer getOfflinePlayer(UUID id);

    OfflinePlayer[] getOfflinePlayers();

    PluginManager getPluginManager();

    ServicesManager getServicesManager();

    BukkitScheduler getScheduler();

    Messenger getMessenger();

    ConsoleCommandSender getConsoleSender();

    PluginCommand getPluginCommand(String name);

    boolean dispatchCommand(CommandSender sender, String commandLine);

    int broadcastMessage(String message);

    Inventory createInventory(InventoryHolder owner, int size, String title);
}
