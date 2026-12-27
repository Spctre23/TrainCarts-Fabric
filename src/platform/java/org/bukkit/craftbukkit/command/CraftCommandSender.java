package org.bukkit.craftbukkit.command;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.rcon.RconConsoleSource;
import net.minecraft.world.entity.Entity;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftPermissions;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.permissions.Permission;

/** Sender of a command that is not an entity */
public abstract class CraftCommandSender implements CommandSender {

    /** Command source that commands of this sender are executed with */
    public abstract CommandSourceStack getCommandSource();

    /** Finds the sender of a command. This is who gets the feedback, and whose permissions count. */
    public static CommandSender getSender(CommandSourceStack stack) {
        CommandSource source = stack.source;
        CraftServer server = (CraftServer) Bukkit.getServer();
        if (source == server.getServer()) {
            return server.getConsoleSender();
        }
        if (source instanceof RconConsoleSource) {
            return new CraftRemoteConsoleCommandSender(stack);
        }
        Entity entity = stack.getEntity();
        if (entity != null) {
            return CraftEntity.getEntity(server, entity);
        }
        return new CraftBlockCommandSender(stack);
    }

    /** Command source to execute commands with, on behalf of a sender */
    public static CommandSourceStack getCommandSource(CommandSender sender) {
        if (sender instanceof CraftCommandSender craftSender) {
            return craftSender.getCommandSource();
        }
        if (sender instanceof CraftEntity entity) {
            return entity.getCommandSource();
        }
        // Sender of a plugin. Runs with the permissions of the console, feedback goes to the sender.
        return ((CraftServer) sender.getServer()).getServer().createCommandSourceStack().withSource(new CommandSource() {
            @Override
            public void sendSystemMessage(net.minecraft.network.chat.Component message) {
                sender.sendMessage(CraftChatMessage.fromComponent(message));
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        });
    }

    @Override
    public void sendMessage(String message) {
        getCommandSource().sendSystemMessage(CraftChatMessage.fromStringOrEmpty(message));
    }

    @Override
    public void sendMessage(String... messages) {
        for (String message : messages) {
            sendMessage(message);
        }
    }

    @Override
    public Server getServer() {
        return Bukkit.getServer();
    }

    @Override
    public String getName() {
        return getCommandSource().getTextName();
    }

    @Override
    public boolean isOp() {
        return true;
    }

    @Override
    public void setOp(boolean value) {
        throw new UnsupportedOperationException("Cannot change operator status of " + getName());
    }

    @Override
    public boolean isPermissionSet(String name) {
        return CraftPermissions.lookup(getCommandSource(), name) != null;
    }

    @Override
    public boolean hasPermission(String name) {
        return CraftPermissions.has(getCommandSource(), isOp(), name);
    }

    @Override
    public boolean hasPermission(Permission perm) {
        return CraftPermissions.has(getCommandSource(), isOp(), perm);
    }
}
