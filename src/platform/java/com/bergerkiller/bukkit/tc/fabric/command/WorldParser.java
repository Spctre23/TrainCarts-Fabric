package com.bergerkiller.bukkit.tc.fabric.command;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

/** Parses the name of a world, or the id of a dimension */
public class WorldParser implements ArgumentParser<CommandSender, World>, BlockingSuggestionProvider.Strings<CommandSender> {

    public static ParserDescriptor<CommandSender, World> worldParser() {
        return ParserDescriptor.of(new WorldParser(), World.class);
    }

    @Override
    public ArgumentParseResult<World> parse(CommandContext<CommandSender> context, CommandInput input) {
        String name = input.readString();
        World world = Bukkit.getWorld(name);
        return world == null ? ArgumentParseResult.failure(new IllegalArgumentException("World '" + name + "' does not exist"))
                : ArgumentParseResult.success(world);
    }

    @Override
    public Iterable<String> stringSuggestions(CommandContext<CommandSender> context, CommandInput input) {
        return Bukkit.getWorlds().stream().map(World::getName).toList();
    }
}
