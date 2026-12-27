package com.bergerkiller.bukkit.tc.fabric.command;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import com.bergerkiller.bukkit.tc.fabric.TrainCartsCommands;
import com.google.gson.JsonElement;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.JsonOps;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.json.JSONOptions;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryOps;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.CraftCommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.component.CommandComponent;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.internal.CommandRegistrationHandler;

/** Command manager that registers the commands on a Fabric server */
public class FabricCommandManager extends CommandManager<CommandSender> {
    private static final GsonComponentSerializer COMPONENT_SERIALIZER = GsonComponentSerializer.builder()
            .options(JSONOptions.byDataVersion().at(SharedConstants.getCurrentVersion().dataVersion().version()))
            .build();

    public FabricCommandManager(ExecutionCoordinator<CommandSender> executionCoordinator) {
        super(executionCoordinator, CommandRegistrationHandler.nullCommandRegistrationHandler());
        parserRegistry().registerParser(WorldParser.worldParser());
        commandRegistrationHandler(new RegistrationHandler());
        registerDefaultExceptionHandlers(
                message -> message.first().sender().sendMessage(ChatColor.RED + message.first().formatCaption(message.second(), message.third())),
                error -> Bukkit.getLogger().log(Level.SEVERE, error.first(), error.second()));
    }

    @Override
    public boolean hasPermission(CommandSender sender, String permission) {
        return permission.isEmpty() || sender.hasPermission(permission);
    }

    /** Sends chat components to a command sender */
    public static Audience audience(CommandSender sender) {
        return new Audience() {
            @Override
            @SuppressWarnings({"deprecation", "UnstableApiUsage"})
            public void sendMessage(Identity source, Component message, MessageType type) {
                JsonElement json = COMPONENT_SERIALIZER.serializeToTree(message);
                RegistryOps<JsonElement> ops = ((CraftServer) Bukkit.getServer()).getServer().registryAccess().createSerializationContext(JsonOps.INSTANCE);
                CraftCommandSender.getCommandSource(sender).sendSystemMessage(ComponentSerialization.CODEC.parse(ops, json).getOrThrow());
            }
        };
    }

    private final class RegistrationHandler implements CommandRegistrationHandler<CommandSender> {
        @Override
        public boolean registerCommand(Command<CommandSender> command) {
            CommandComponent<CommandSender> root = command.rootComponent();
            register(root.name(), root.name());
            for (String alias : root.alternativeAliases()) {
                register(alias, root.name());
            }
            return true;
        }

        private void register(String label, String root) {
            TrainCartsCommands.register(label, new TrainCartsCommands.Handler() {
                @Override
                public void execute(CommandSender sender, String input) {
                    commandExecutor().executeCommand(sender, input);
                }

                @Override
                public CompletableFuture<Suggestions> suggest(CommandSender sender, String input, SuggestionsBuilder builder) {
                    return suggestionFactory().suggest(sender, input).thenApply(result -> {
                        int trimmed = builder.getInput().length() - result.commandInput().length();
                        SuggestionsBuilder suggestions = builder.createOffset(trimmed + result.commandInput().cursor());
                        result.list().forEach(suggestion -> suggestions.suggest(suggestion.suggestion()));
                        return suggestions.build();
                    });
                }

                @Override
                public boolean canUse(CommandSender sender) {
                    for (Command<CommandSender> command : commands()) {
                        if (command.rootComponent().name().equals(root) && testPermission(sender, command.commandPermission()).allowed()) {
                            return true;
                        }
                    }
                    return false;
                }
            });
        }
    }
}
