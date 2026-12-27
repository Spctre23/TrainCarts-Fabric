package com.bergerkiller.bukkit.tc.fabric.test;

import com.bergerkiller.bukkit.tc.TrainCarts;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.bukkit.Bukkit;

public class StartupTest {
    @GameTest
    public void pluginsAreEnabled(GameTestHelper helper) {
        helper.assertTrue(Bukkit.getPluginManager().isPluginEnabled("BKCommonLib"), "BKCommonLib must be enabled");
        helper.assertTrue(TrainCarts.plugin != null && TrainCarts.plugin.isEnabled(), "TrainCarts must be enabled");
        helper.succeed();
    }
}
