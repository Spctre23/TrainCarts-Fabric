package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.BaseCommandBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseCommandBlock.class)
public abstract class BaseCommandBlockMixin {

    @WrapOperation(method = "performCommand", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/commands/Commands;performPrefixedCommand(Lnet/minecraft/commands/CommandSourceStack;Ljava/lang/String;)V"))
    private void traincarts$onCommand(Commands commands, CommandSourceStack source, String command, Operation<Void> original) {
        String newCommand = CraftEventFactory.serverCommand(source, command);
        if (newCommand != null) {
            original.call(commands, source, newCommand);
        }
    }
}
