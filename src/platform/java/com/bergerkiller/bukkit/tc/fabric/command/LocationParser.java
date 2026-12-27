package com.bergerkiller.bukkit.tc.fabric.command;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.command.CraftCommandSender;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;
import org.incendo.cloud.parser.ArgumentParseResult;
import org.incendo.cloud.parser.ArgumentParser;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

/** Parses x y z coordinates, which can also be relative to the sender: ~x ~y ~z and ^x ^y ^z */
public class LocationParser implements ArgumentParser<CommandSender, Location>, BlockingSuggestionProvider.Strings<CommandSender> {

    public static ParserDescriptor<CommandSender, Location> locationParser() {
        return ParserDescriptor.of(new LocationParser(), Location.class);
    }

    @Override
    public ArgumentParseResult<Location> parse(CommandContext<CommandSender> context, CommandInput input) {
        CommandSourceStack source = CraftCommandSender.getCommandSource(context.sender());
        StringReader reader = new StringReader(input.remainingInput());
        try {
            Vec3 position = Vec3Argument.vec3(true).parse(reader).getPosition(source);
            input.moveCursor(reader.getCursor());
            return ArgumentParseResult.success(new Location(CraftWorld.of(source.getLevel()), position.x, position.y, position.z));
        } catch (CommandSyntaxException ex) {
            return ArgumentParseResult.failure(ex);
        }
    }

    @Override
    public Iterable<String> stringSuggestions(CommandContext<CommandSender> context, CommandInput input) {
        List<String> parts = new ArrayList<>(List.of(input.remainingInput().split(" ", -1)));
        if (parts.size() > 3) {
            return List.of();
        }
        input.moveCursor(input.remainingInput().lastIndexOf(' ') + 1);
        return parts.getLast().isEmpty() ? List.of("~") : List.of(parts.getLast());
    }
}
