package org.bukkit.permissions;

import java.util.LinkedHashMap;
import java.util.Map;

public class Permission {
    public static final PermissionDefault DEFAULT_PERMISSION = PermissionDefault.OP;

    private final String name;
    private final Map<String, Boolean> children = new LinkedHashMap<>();
    private PermissionDefault defaultValue;
    private String description;

    public Permission(String name) {
        this(name, null, null);
    }

    public Permission(String name, PermissionDefault defaultValue) {
        this(name, null, defaultValue);
    }

    public Permission(String name, String description, PermissionDefault defaultValue) {
        this.name = name;
        this.description = description == null ? "" : description;
        this.defaultValue = defaultValue == null ? DEFAULT_PERMISSION : defaultValue;
    }

    public String getName() {
        return name;
    }

    public Map<String, Boolean> getChildren() {
        return children;
    }

    public PermissionDefault getDefault() {
        return defaultValue;
    }

    public void setDefault(PermissionDefault value) {
        this.defaultValue = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String value) {
        this.description = value == null ? "" : value;
    }
}
