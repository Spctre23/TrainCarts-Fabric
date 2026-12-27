package com.bergerkiller.bukkit.tc.fabric.bridge;

/** Implemented by all minecarts */
public interface MinecartBridge {
    double traincarts$getMaxSpeed();

    void traincarts$setMaxSpeed(double maxSpeed);
}
