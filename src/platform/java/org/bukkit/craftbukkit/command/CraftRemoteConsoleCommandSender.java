package org.bukkit.craftbukkit.command;

import net.minecraft.commands.CommandSourceStack;
import org.bukkit.command.RemoteConsoleCommandSender;

public class CraftRemoteConsoleCommandSender extends CraftCommandSender implements RemoteConsoleCommandSender {
    private final CommandSourceStack stack;

    public CraftRemoteConsoleCommandSender(CommandSourceStack stack) {
        this.stack = stack;
    }

    @Override
    public CommandSourceStack getCommandSource() {
        return stack;
    }
}
