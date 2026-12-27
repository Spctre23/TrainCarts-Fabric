package com.bergerkiller.bukkit.common.server;

import com.bergerkiller.bukkit.common.Logging;
import com.bergerkiller.bukkit.common.offline.OfflineWorld;
import com.bergerkiller.bukkit.common.resources.ResourceCategory;
import com.bergerkiller.bukkit.common.resources.ResourceKey;
import com.bergerkiller.bukkit.common.utils.CommonUtil;
import com.bergerkiller.bukkit.common.utils.WorldUtil;
import com.bergerkiller.bukkit.common.world.LoadableWorld;
import com.bergerkiller.generated.net.minecraft.resources.IdentifierHandle;
import com.bergerkiller.generated.net.minecraft.server.MinecraftServerHandle;
import com.bergerkiller.generated.net.minecraft.server.level.ServerLevelHandle;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// Replaces the class of BKCommonLib. The Fabric server is handled as if it is a Spigot server, except
// that worlds are stored like Minecraft does it since 26.1, which is also the format used by Paper.
public class SpigotServer extends CraftBukkitServer {

    @Override
    public boolean canLoadClassPath(String classPath) {
        // Mixins and class tweakers change these classes when they are loaded. The .class files don't have
        // those changes, and so can't be used to find out what members there are.
        return !classPath.startsWith("net.minecraft.");
    }

    @Override
    public String getServerDescription() {
        // There is no server in unit tests
        return Bukkit.getServer() == null ? "Fabric" : super.getServerDescription();
    }

    /**
     * Gets whether the PaperMC server of Bukkit is used. If true, the Paper
     * API is available.
     * 
     * @return True if PaperMC is used
     */
    public boolean isPaperServer() {
        return false;
    }

    @Override
    public LoadableWorld getLoadableWorld(World world) {
        String levelName = MinecraftServerHandle.instance().getLevelName();
        File mainWorldFolder = new File(Bukkit.getWorldContainer(), levelName);
        return getPaperLoadableWorld(mainWorldFolder, world);
    }

    private PaperLoadableWorld getPaperLoadableWorld(File mainWorldFolder, World world) {
        return new PaperLoadableWorld(mainWorldFolder, ServerLevelHandle.fromBukkit(world).getDimensionKey(), OfflineWorld.of(world));
    }

    @Override
    public Collection<LoadableWorld> getLoadableWorlds() {
        // On older versions of Paper, no migration to the new world format will occur
        // Look up the main server-configured level-name
        // Note: could also use the Paper-only Server#getLevelDirectory() API
        String levelName = MinecraftServerHandle.instance().getLevelName();
        final File mainWorldFolder = new File(Bukkit.getWorldContainer(), levelName);

        // Include all worlds that are already loaded
        List<PaperLoadableWorld> loadedWorlds = Bukkit.getWorlds().stream()
                .map(w -> getPaperLoadableWorld(mainWorldFolder, w))
                .collect(Collectors.toList());

        List<LoadableWorld> loadableWorlds = new ArrayList<>(loadedWorlds);

        // List all dimensions in the main level-name folder
        // Skip those that are already loaded
        File dimensionsFolder = new File(mainWorldFolder, "dimensions");
        File[] namespaceFolders = dimensionsFolder.listFiles();
        if (namespaceFolders != null) {
            for (File namespaceFolder : namespaceFolders) {
                String namespace = makeNameKeySafe(namespaceFolder.getName());
                File[] dimensionFolders = namespaceFolder.listFiles();
                if (dimensionFolders == null) {
                    continue;
                }

                for (File dimensionFolder : dimensionFolders) {
                    if (!dimensionFolder.isDirectory()) {
                        continue;
                    }
                    String dimension = makeNameKeySafe(dimensionFolder.getName());

                    // Check not already loaded
                    boolean loaded = false;
                    for (PaperLoadableWorld loadedWorld : loadedWorlds) {
                        if (loadedWorld.dimensionNamespace.equals(namespace) && loadedWorld.dimensionName.equals(dimension)) {
                            loaded = true;
                            break;
                        }
                    }
                    if (loaded) {
                        continue;
                    }

                    ResourceKey<World> dimensionKey = ResourceKey.fromPath(ResourceCategory.dimension, namespace, dimension);
                    if (dimensionKey == null) {
                        Logging.LOGGER.warning("Dimension folder has an invalid name: " + dimensionFolder);
                    } else {
                        loadableWorlds.add(new PaperLoadableWorld(mainWorldFolder, dimensionKey, null));
                    }
                }
            }
        }

        // List all other folders in the "world container" that contain a level.dat
        // These worlds will be migrated to be a main-world dimension when loaded
        File[] subFolders = Bukkit.getWorldContainer().listFiles();
        if (subFolders != null) {
            for (File subFolder : subFolders) {
                if (mainWorldFolder.equals(subFolder)) {
                    continue;
                }
                if (!new File(subFolder, "level.dat").exists()) {
                    continue;
                }

                loadableWorlds.add(new ConvertedSpigotLoadableWorld(subFolder.getName(), subFolder, null));
            }
        }

        // Count for all names in use, how many times it is used
        Map<String, Integer> byNameCounts = new HashMap<>();
        for (LoadableWorld w : loadableWorlds) {
            for (String n : w.getNames()) {
                byNameCounts.merge(n, 1, Integer::sum);
            }
        }

        // Eliminate all ambiguous cases of world names in the getNames() listing
        // This guarantees a name will never match more than one world
        // If multiple namespaces declare the same world name, then loading the world will require
        // passing that namespace as a prefix.
        for (Iterator<LoadableWorld> iter = loadableWorlds.iterator(); iter.hasNext(); ) {
            LoadableWorld loadableWorld = iter.next();

            // Spigot worlds can only be addressed by the legacy spigot name
            if (!(loadableWorld instanceof PaperLoadableWorld)) {
                continue;
            }

            // Remove names that have a count of more than 1.
            ((PaperLoadableWorld) loadableWorld).names.removeIf(n -> byNameCounts.getOrDefault(n, 0) > 1);

            // Avoid name-less worlds (not addressable), so remove those
            // Can happen when mixed-case duplicate worlds exist
            if (((PaperLoadableWorld) loadableWorld).names.isEmpty()) {
                iter.remove();
            }
        }

        return loadableWorlds;
    }

    private static String makeNameKeySafe(String name) {
        return name.toLowerCase(Locale.ENGLISH);
    }

    @Override
    public String getServerName() {
        return "Fabric";
    }

    protected static class PaperLoadableWorld implements LoadableWorld {
        private final File worldFolder;
        private final ResourceKey<World> dimensionKey;
        private final String dimensionNamespace;
        private final String dimensionName;
        private final File dimensionFolder;
        private final List<String> names;
        private OfflineWorld world;

        public PaperLoadableWorld(File worldFolder, ResourceKey<World> dimensionKey, OfflineWorld world) {
            if (dimensionKey == null) {
                throw new IllegalArgumentException("Dimension key for world " + worldFolder + " is null");
            }

            this.worldFolder = worldFolder;

            this.dimensionKey = dimensionKey;
            IdentifierHandle identifier = dimensionKey.getName();
            this.dimensionNamespace = identifier.getNamespace();
            this.dimensionName = identifier.getName();
            this.dimensionFolder = new File(worldFolder,
                    "dimensions" + File.separator +
                            dimensionNamespace + File.separator +
                            dimensionName);
            this.names = new ArrayList<>(4);

            // For the 3 main dimensions, also include the legacy spigot world name as a valid matching name
            // This ensures old pre-paper configurations stay functional
            if (this.dimensionNamespace.equals("minecraft")) {
                if (this.dimensionName.equals("overworld")) {
                    this.names.add(worldFolder.getName());
                } else if (this.dimensionName.equals("the_nether")) {
                    this.names.add(worldFolder.getName() + "_nether");
                } else if (this.dimensionName.equals("the_end")) {
                    this.names.add(worldFolder.getName() + "_the_end");
                }
            }

            // Name of the Bukkit world, see CraftWorld
            if (this.names.isEmpty()) {
                this.names.add(this.dimensionNamespace + "_" + this.dimensionName.replace('/', '_'));
            }

            this.names.add(this.dimensionName);
            this.names.add(this.dimensionNamespace + ":" + dimensionName);
            this.names.add(worldFolder.getName() + "/" + dimensionNamespace + ":" + dimensionName);
            this.world = world;
        }

        @Override
        public String getDisplayName() {
            return names.get(0);
        }

        @Override
        public Collection<String> getNames() {
            return Collections.unmodifiableList(names);
        }

        @Override
        public Format getFormat() {
            return Format.PAPER;
        }

        @Override
        public World getWorld() {
            // Look up by name for the first time. Next time we can do it by UUID efficiently using the
            // OfflineWorld API.
            if (world == null) {
                World loadedWorld = WorldUtil.getWorldByDimensionKey(this.dimensionKey);
                if (loadedWorld != null) {
                    world = OfflineWorld.of(loadedWorld);
                    return loadedWorld;
                } else {
                    return null;
                }
            }

            return world.getLoadedWorld();
        }

        @Override
        public File getRootFolder() {
            return worldFolder;
        }

        @Override
        public File getDimensionFolder() {
            return dimensionFolder;
        }

        @Override
        public File getLevelFile() {
            return new File(worldFolder, "level.dat");
        }

        @Override
        public File getRegionFolder() {
            File regionFolder = new File(getDimensionFolder(), "region");
            return regionFolder.isDirectory() ? regionFolder : null;
        }

        @Override
        public WorldCreator getWorldCreator() {
            // Convert dimension key to Bukkit NamespacedKey
            Class<?> namespacedKeyType = CommonUtil.getClass("org.bukkit.NamespacedKey");
            Method ofKeyMethod;
            try {
                ofKeyMethod = WorldCreator.class.getMethod("ofKey", namespacedKeyType);
            } catch (Throwable t) {
                throw new UnsupportedOperationException("Missing ofKey method in WorldCreator", t);
            }

            Object namespacedKey = dimensionKey.getName().toBukkit();
            try {
                return (WorldCreator) ofKeyMethod.invoke(null, namespacedKey);
            } catch (Throwable t) {
                throw new IllegalStateException("Failed to create world creator", t);
            }
        }

        @Override
        public String toString() {
            return "PaperLoadableWorld{" +
                    "format=" + getFormat() +
                    ", displayName='" + getDisplayName() + '\'' +
                    ", worldFolder='" + worldFolder + '\'' +
                    ", dimensionNamespace='" + dimensionNamespace + '\'' +
                    ", dimensionName='" + dimensionName + '\'' +
                    ", world=" + getWorld() +
                    '}';
        }
    }

    protected static class ConvertedSpigotLoadableWorld extends SpigotLoadableWorld {

        public ConvertedSpigotLoadableWorld(String worldName, File worldFolder, OfflineWorld world) {
            super(worldName, worldFolder, world);
        }

        @Override
        public Format getFormat() {
            return Format.SPIGOT_CONVERTED;
        }
    }
}
