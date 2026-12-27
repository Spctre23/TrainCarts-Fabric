package org.bukkit.craftbukkit.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.craftbukkit.block.CraftBlock;

/** Command block, or a function that is not run by an entity */
public class CraftBlockCommandSender extends CraftCommandSender implements BlockCommandSender {
    private final CommandSourceStack stack;

    public CraftBlockCommandSender(CommandSourceStack stack) {
        this.stack = stack;
    }

    @Override
    public CommandSourceStack getCommandSource() {
        return stack;
    }

    @Override
    public Block getBlock() {
        return CraftBlock.at(stack.getLevel(), BlockPos.containing(stack.getPosition()));
    }
}
