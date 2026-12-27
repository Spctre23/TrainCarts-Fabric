package com.bergerkiller.bukkit.common.server.test;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;

/**
 * Replaces the class of BKCommonLib, which creates an instance of a CraftBukkit server. It is only used by unit tests.
 * The registries of Minecraft are initialized, but there is no server.
 */
public class TestServerFactory {

    public static void initTestServer() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Items can only be created once their default components are known. A server does this when it loads its data packs.
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach(pending -> pending.apply());
    }
}
