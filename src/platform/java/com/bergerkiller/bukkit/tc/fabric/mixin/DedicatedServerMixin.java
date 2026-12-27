package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.rcon.RconConsoleSource;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DedicatedServer.class)
public abstract class DedicatedServerMixin {
    @Shadow @Final
    private RconConsoleSource rconConsoleSource;

    @WrapOperation(method = "handleConsoleInputs", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/commands/Commands;performPrefixedCommand(Lnet/minecraft/commands/CommandSourceStack;Ljava/lang/String;)V"))
    private void traincarts$onConsoleCommand(Commands commands, CommandSourceStack source, String command, Operation<Void> original) {
        String newCommand = CraftEventFactory.serverCommand(source, command);
        if (newCommand != null) {
            original.call(commands, source, newCommand);
        }
    }

    @WrapOperation(method = "runCommand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/dedicated/DedicatedServer;executeBlocking(Ljava/lang/Runnable;)V"))
    private void traincarts$onRemoteCommand(DedicatedServer server, Runnable runnable, Operation<Void> original, String command) {
        original.call(server, (Runnable) () -> {
            CommandSourceStack source = rconConsoleSource.createCommandSourceStack();
            String newCommand = CraftEventFactory.remoteCommand(source, command);
            if (command.equals(newCommand)) {
                runnable.run();
            } else if (newCommand != null) {
                server.getCommands().performPrefixedCommand(source, newCommand);
            }
        });
    }
}
