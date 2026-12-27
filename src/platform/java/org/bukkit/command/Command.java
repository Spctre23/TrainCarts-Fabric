package org.bukkit.command;

import java.util.ArrayList;
import java.util.List;

/** A command that is handled by a plugin. Is made available as a Brigadier command by the {@link CommandMap} */
public abstract class Command {
    private final String name;
    private List<String> aliases;
    protected String description;
    protected String usageMessage;
    private String permission;

    protected Command(String name) {
        this(name, "", "/" + name, new ArrayList<>());
    }

    protected Command(String name, String description, String usageMessage, List<String> aliases) {
        this.name = name;
        this.description = description;
        this.usageMessage = usageMessage;
        this.aliases = new ArrayList<>(aliases);
    }

    public abstract boolean execute(CommandSender sender, String commandLabel, String[] args);

    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        return List.of();
    }

    public String getName() {
        return name;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public boolean testPermissionSilent(CommandSender target) {
        if (permission == null || permission.isEmpty()) {
            return true;
        }
        for (String p : permission.split(";")) {
            if (target.hasPermission(p)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public Command setAliases(List<String> aliases) {
        this.aliases = new ArrayList<>(aliases);
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Command setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getUsage() {
        return usageMessage;
    }

    public Command setUsage(String usage) {
        this.usageMessage = usage;
        return this;
    }
}
