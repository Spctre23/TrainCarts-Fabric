package org.bukkit.permissions;

public interface Permissible extends ServerOperator {
    boolean isPermissionSet(String name);

    boolean hasPermission(String name);

    boolean hasPermission(Permission perm);
}
