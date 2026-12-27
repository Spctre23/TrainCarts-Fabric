package org.bukkit.event.player;

import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

/** Fired when the sign editor is about to be opened for a player */
public class PlayerSignOpenEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    private final Sign sign;
    private final Side side;
    private final Cause cause;
    private boolean cancelled = false;

    public PlayerSignOpenEvent(Player player, Sign sign, Side side, Cause cause) {
        super(player);
        this.sign = sign;
        this.side = side;
        this.cause = cause;
    }

    public Sign getSign() {
        return sign;
    }

    public Side getSide() {
        return side;
    }

    public Cause getCause() {
        return cause;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    public enum Cause {
        INTERACT, PLACE, PLUGIN, UNKNOWN
    }
}
