package com.bergerkiller.bukkit.tc.fabric.mixin;

import com.bergerkiller.bukkit.tc.fabric.bridge.ServerStartBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements ServerStartBridge {
    @Shadow private long nextTickTimeNanos;

    // Name is that of CraftBukkit, as used by BKCommonLib
    private boolean hasStopped;

    @Unique private volatile boolean traincarts$starting;

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void traincarts$setStopped(CallbackInfo ci) {
        hasStopped = true;
    }

    @Override
    public void traincarts$runStartupTask(Runnable task) {
        traincarts$starting = true;
        try {
            task.run();
        } finally {
            // Must be before the watchdog looks at it again. The time is not made up for with extra ticks.
            nextTickTimeNanos = Util.getNanos();
            traincarts$starting = false;
        }
    }

    /** Only used by the watchdog, from another thread */
    @Inject(method = "getNextTickTime", at = @At("HEAD"), cancellable = true)
    private void traincarts$notStuckWhileStarting(CallbackInfoReturnable<Long> cir) {
        if (traincarts$starting) {
            cir.setReturnValue(Util.getNanos());
        }
    }
}
