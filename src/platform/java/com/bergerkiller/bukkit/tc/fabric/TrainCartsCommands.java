package com.bergerkiller.bukkit.tc.fabric;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.CraftCommandSender;

/**
 * Makes the commands of the plugins available on the server. Everything after the command name is handled by the
 * plugin itself, because the arguments of Minecraft are stricter in what characters they allow in, for example, train names.
 */
public final class TrainCartsCommands {
    private static final Map<String, Handler> HANDLERS = new LinkedHashMap<>();
    private static boolean changed = false;

    public interface Handler {
        /** @param input command without the /, starting with the command name */
        void execute(CommandSender sender, String input);

        CompletableFuture<Suggestions> suggest(CommandSender sender, String input, SuggestionsBuilder builder);

        boolean canUse(CommandSender sender);
    }

    private TrainCartsCommands() {
    }

    static void init() {
        // Also called when data packs are reloaded, which creates a new dispatcher
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                HANDLERS.forEach((label, handler) -> addToDispatcher(dispatcher, label, handler)));
    }

    /** Forgets the commands of the previous server run by this process */
    static void clear() {
        HANDLERS.clear();
    }

    /** Players must be told about commands that are registered while they are on the server */
    static void tick(MinecraftServer server) {
        if (changed) {
            changed = false;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                server.getCommands().sendCommands(player);
            }
        }
    }

    public static void register(String label, Handler handler) {
        if (HANDLERS.putIfAbsent(label, handler) == null) {
            addToDispatcher(((CraftServer) Bukkit.getServer()).getServer().getCommands().getDispatcher(), label, handler);
            changed = true;
        }
    }

    /** Registers a command of the Bukkit API */
    public static void register(MinecraftServer server, String label, Command command) {
        register(label, new Handler() {
            private String[] args(String input) {
                String args = input.length() <= label.length() ? "" : input.substring(label.length() + 1);
                return args.isEmpty() ? new String[0] : args.split(" ", -1);
            }

            @Override
            public void execute(CommandSender sender, String input) {
                command.execute(sender, label, args(input.stripTrailing()));
            }

            @Override
            public CompletableFuture<Suggestions> suggest(CommandSender sender, String input, SuggestionsBuilder builder) {
                String[] args = args(input);
                SuggestionsBuilder lastArg = builder.createOffset(builder.getInput().lastIndexOf(' ') + 1);
                command.tabComplete(sender, label, args.length == 0 ? new String[] { "" } : args).forEach(lastArg::suggest);
                return lastArg.buildFuture();
            }

            @Override
            public boolean canUse(CommandSender sender) {
                return command.testPermissionSilent(sender);
            }
        });
    }

    private static void addToDispatcher(CommandDispatcher<CommandSourceStack> dispatcher, String label, Handler handler) {
        dispatcher.register(Commands.literal(label)
                .requires(source -> Bukkit.getServer() != null && handler.canUse(CraftCommandSender.getSender(source)))
                .executes(context -> execute(context, handler))
                .then(Commands.argument("args", StringArgumentType.greedyString())
                        .suggests((context, builder) -> handler.suggest(CraftCommandSender.getSender(context.getSource()), getInput(context), builder))
                        .executes(context -> execute(context, handler))));
    }

    /** Input of the command itself. The full input is longer if the command is run by /execute. */
    private static String getInput(CommandContext<CommandSourceStack> context) {
        return context.getInput().substring(context.getLastChild().getNodes().getFirst().getRange().getStart());
    }

    private static int execute(CommandContext<CommandSourceStack> context, Handler handler) {
        handler.execute(CraftCommandSender.getSender(context.getSource()), getInput(context));
        return com.mojang.brigadier.Command.SINGLE_SUCCESS;
    }
}
