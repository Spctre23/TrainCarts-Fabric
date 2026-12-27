package org.bukkit.event.server;

import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/** Fired before a command is executed by the console, a command block or a remote console. Has no leading slash. */
public class ServerCommandEvent extends ServerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private String command;
    private final CommandSender sender;
    private boolean cancelled = false;

    public ServerCommandEvent(CommandSender sender, String command) {
        this.command = command;
        this.sender = sender;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String message) {
        this.command = message;
    }

    public CommandSender getSender() {
        return sender;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
