package org.bukkit.command;

import java.util.List;

import org.bukkit.plugin.Plugin;

public final class PluginCommand extends Command {
    private final Plugin owningPlugin;
    private CommandExecutor executor;

    public PluginCommand(String name, Plugin owner) {
        super(name);
        this.owningPlugin = owner;
        this.executor = owner;
    }

    public Plugin getPlugin() {
        return owningPlugin;
    }

    public void setExecutor(CommandExecutor executor) {
        this.executor = executor == null ? owningPlugin : executor;
    }

    public CommandExecutor getExecutor() {
        return executor;
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        return owningPlugin.isEnabled() && testPermissionSilent(sender) && executor.onCommand(sender, this, commandLabel, args);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        List<String> result = executor instanceof TabCompleter completer ? completer.onTabComplete(sender, this, alias, args) : null;
        return result == null ? List.of() : result;
    }
}
