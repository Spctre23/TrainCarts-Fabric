package org.bukkit.craftbukkit.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.ConsoleCommandSender;

public class CraftConsoleCommandSender extends CraftCommandSender implements ConsoleCommandSender {
    private final MinecraftServer server;

    public CraftConsoleCommandSender(MinecraftServer server) {
        this.server = server;
    }

    @Override
    public CommandSourceStack getCommandSource() {
        return server.createCommandSourceStack();
    }

    @Override
    public void sendMessage(String message) {
        server.sendSystemMessage(org.bukkit.craftbukkit.util.CraftChatMessage.fromStringOrEmpty(message));
    }

    @Override
    public String getName() {
        return "CONSOLE";
    }

    @Override
    public boolean isPermissionSet(String name) {
        return true;
    }

    @Override
    public boolean hasPermission(String name) {
        return true;
    }

    @Override
    public boolean hasPermission(org.bukkit.permissions.Permission perm) {
        return true;
    }
}
