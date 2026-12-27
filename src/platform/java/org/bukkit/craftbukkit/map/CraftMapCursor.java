package org.bukkit.craftbukkit.map;

import java.util.Locale;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.map.MapCursor;

public final class CraftMapCursor {

    private CraftMapCursor() {
    }

    public static final class CraftType {

        private CraftType() {
        }

        public static MapCursor.Type minecraftToBukkit(MapDecorationType type) {
            return MapCursor.Type.valueOf(BuiltInRegistries.MAP_DECORATION_TYPE.getKey(type).getPath().toUpperCase(Locale.ROOT));
        }

        public static MapCursor.Type minecraftHolderToBukkit(Holder<MapDecorationType> type) {
            return minecraftToBukkit(type.value());
        }

        public static Holder<MapDecorationType> bukkitToMinecraftHolder(MapCursor.Type type) {
            return BuiltInRegistries.MAP_DECORATION_TYPE.get(CraftNamespacedKey.toMinecraft(type.getKey())).orElseThrow();
        }
    }
}
