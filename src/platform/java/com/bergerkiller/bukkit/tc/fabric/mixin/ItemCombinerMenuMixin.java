package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.MenuBridge;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void traincarts$allowWithoutBlock(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!((MenuBridge) this).traincarts$checksReachable()) {
            cir.setReturnValue(true);
        }
    }
}
