package com.bergerkiller.bukkit.tc.utils;

import org.bukkit.OfflinePlayer;

/**
 * Money of players. Can be implemented by another mod and set using
 * {@link com.bergerkiller.bukkit.tc.TrainCarts#setEconomy(Economy)} to make
 * ticket signs and selling of tickets work.
 */
public interface Economy {
    /** Formats an amount of money as text */
    String format(double amount);

    double getBalance(OfflinePlayer player);

    boolean has(OfflinePlayer player, double amount);

    /** @return whether the amount was taken from the player */
    boolean withdrawPlayer(OfflinePlayer player, double amount);

    /** @return whether the amount was given to the player */
    boolean depositPlayer(OfflinePlayer player, double amount);
}
