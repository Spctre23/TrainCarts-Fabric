package com.bergerkiller.bukkit.tc.fabric;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import com.bergerkiller.bukkit.common.internal.CommonPlugin;
import com.bergerkiller.bukkit.tc.TrainCarts;
import com.bergerkiller.bukkit.tc.fabric.bridge.ServerStartBridge;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.TicketType;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entrypoint of the mod. TrainCarts and BKCommonLib run as plugins on a small Bukkit-compatible layer.
 * They are enabled when the levels are loaded, and disabled before the players and levels are saved.
 */
public final class TrainCartsMod implements ModInitializer {
    /** Used to keep the chunks of trains loaded. Entities keep moving, also when there are no players in the level. */
    public static final TicketType PLUGIN_TICKET = new TicketType(TicketType.NO_TIMEOUT,
            TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);

    private static CraftServer server;

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.TICKET_TYPE, Identifier.fromNamespaceAndPath("traincarts", "plugin"), PLUGIN_TICKET);
        FabricEvents.init();
        PluginChannels.init();
        TrainCartsCommands.init();
        ServerLifecycleEvents.SERVER_STARTED.register(s ->
                ((ServerStartBridge) s).traincarts$runStartupTask(() -> enable(s)));
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> disable());
        ServerTickEvents.START_SERVER_TICK.register(s -> {
            if (server != null) {
                server.getScheduler().mainThreadHeartbeat();
                TrainCartsCommands.tick(s);
            }
        });
    }

    private static void enable(MinecraftServer minecraftServer) {
        CraftRegistry.setMinecraftRegistry(minecraftServer.registryAccess());
        server = new CraftServer(minecraftServer);
        Bukkit.setServer(server);

        SimplePluginManager pluginManager = (SimplePluginManager) server.getPluginManager();
        JavaPlugin library = new CommonPlugin();
        pluginManager.loadPlugin(library);
        JavaPlugin trainCarts = new TrainCarts();
        pluginManager.loadPlugin(trainCarts);
        List<JavaPlugin> addons = loadAddons(pluginManager);
        pluginManager.enablePlugin(library);
        pluginManager.enablePlugin(trainCarts);
        addons.forEach(pluginManager::enablePlugin);
    }

    /** An add-on that fails to load does not prevent the server from starting */
    private static List<JavaPlugin> loadAddons(SimplePluginManager pluginManager) {
        List<JavaPlugin> addons = new ArrayList<>();
        for (EntrypointContainer<TrainCartsAddon> container : FabricLoader.getInstance()
                .getEntrypointContainers(TrainCartsAddon.ENTRYPOINT, TrainCartsAddon.class)) {
            try {
                JavaPlugin addon = container.getEntrypoint().createPlugin();
                pluginManager.loadPlugin(addon);
                addons.add(addon);
            } catch (Throwable t) {
                server.getLogger().log(Level.SEVERE, "Failed to load TrainCarts add-on " + container.getProvider().getMetadata().getName(), t);
            }
        }
        return addons;
    }

    private static void disable() {
        if (server != null) {
            ((SimplePluginManager) server.getPluginManager()).disablePlugins();
            server.getScheduler().shutdown();
            server = null;
            TrainCartsCommands.clear();
            FabricEvents.clear();
        }
    }
}
