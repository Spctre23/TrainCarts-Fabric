package com.bergerkiller.bukkit.tc.fabric.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.brigadier.parser.WrappedBrigadierParser;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ParserDescriptor;

/** Parses an item in the same format as the /give command, for example stick[item_model="a:b"] */
public final class ItemStackParser {

    private ItemStackParser() {
    }

    public static ParserDescriptor<CommandSender, ItemStack> itemStackParser() {
        WrappedBrigadierParser<CommandSender, ItemInput> parser = new WrappedBrigadierParser<>(() -> {
            MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
            return ItemArgument.item(CommandBuildContext.simple(server.registryAccess(), server.getWorldData().enabledFeatures()));
        });
        return ParserDescriptor.of(parser.flatMapSuccess((context, item) -> {
            try {
                return ArgumentParseResult.successFuture(CraftItemStack.asCraftMirror(item.createItemStack(1)));
            } catch (CommandSyntaxException ex) {
                return ArgumentParseResult.failureFuture(ex);
            }
        }), ItemStack.class);
    }
}
