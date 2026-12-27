package org.bukkit.craftbukkit;

import java.util.Locale;

import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.minecraft.resources.Identifier;
import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;

/**
 * Checks permissions using the Fabric permission API, which permission mods provide the values for.
 * Falls back to the default of the permission when no value is set. The permission
 * <i>train.command.destroy</i> is requested as <i>train:command.destroy</i>.
 */
public final class CraftPermissions {

    private CraftPermissions() {
    }

    /** Value set by a permission mod, null if not set */
    public static Boolean lookup(Object owner, String name) {
        Identifier id = toIdentifier(name);
        if (id == null || !(owner instanceof PermissionContextOwner contextOwner)) {
            return null;
        }
        return contextOwner.checkPermission(PermissionNode.of(id));
    }

    public static boolean has(Object owner, boolean isOp, String name) {
        Boolean value = lookup(owner, name);
        if (value != null) {
            return value;
        }
        Permission permission = Bukkit.getPluginManager().getPermission(name);
        return (permission == null ? Permission.DEFAULT_PERMISSION : permission.getDefault()).getValue(isOp);
    }

    public static boolean has(Object owner, boolean isOp, Permission permission) {
        Boolean value = lookup(owner, permission.getName());
        return value == null ? permission.getDefault().getValue(isOp) : value;
    }

    static Identifier toIdentifier(String name) {
        String lower = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_");
        int index = lower.indexOf('.');
        return index <= 0 ? Identifier.tryBuild("traincarts", lower) : Identifier.tryBuild(lower.substring(0, index), lower.substring(index + 1));
    }
}
