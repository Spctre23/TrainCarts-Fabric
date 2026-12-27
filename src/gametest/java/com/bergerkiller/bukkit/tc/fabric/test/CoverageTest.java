package com.bergerkiller.bukkit.tc.fabric.test;

import java.util.List;

import com.bergerkiller.bukkit.common.block.InputDialogAnvil;
import com.bergerkiller.bukkit.common.config.ConfigurationNode;
import com.bergerkiller.bukkit.tc.TrainCarts;
import com.bergerkiller.bukkit.tc.attachments.api.AttachmentType;
import com.bergerkiller.bukkit.tc.attachments.api.AttachmentTypeRegistry;
import com.bergerkiller.bukkit.tc.controller.MinecartGroup;
import com.bergerkiller.bukkit.tc.controller.MinecartGroupStore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.level.block.Blocks;

/** Runs as much of the code as possible, to find parts of the server that are missing */
public class CoverageTest {

    /** Lets a train with a player pass a sign on each of the tracks */
    private static void passSigns(GameTestHelper helper, String[][] signs) {
        Errors.track();
        TestPlayer player = new TestPlayer(helper, "passenger", 4, TrainTest.RAIL_Y, 4);
        for (int z = 0; z < signs.length; z++) {
            TrainTest.placeTrack(helper, z);
            TrainTest.placeSign(helper, 4, z, signs[z]);
        }
        helper.runAfterDelay(3, () -> {
            for (int z = 0; z < signs.length; z++) {
                MinecartGroup group = TrainTest.spawn(helper, z == 1 ? "s" : "m", 1, z, 0.2);
                if (z == 0) {
                    group.head().getEntity().setPassenger(player.bukkit());
                }
            }
        });
        helper.runAfterDelay(70, () -> {
            player.close();
            removeTrains(helper);
            Errors.assertNone(helper);
            helper.succeed();
        });
    }

    private static void removeTrains(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(new BlockPos(4, 4, 4));
        for (MinecartGroup group : List.copyOf(MinecartGroupStore.getGroups())) {
            if (group.isEmpty() || group.head().getEntity().getLocation().distance(new org.bukkit.Location(
                    group.getWorld(), center.getX(), center.getY(), center.getZ())) < 12.0) {
                group.destroy();
            }
        }
    }

    @GameTest(maxTicks = 100)
    public void signsForPlayers(GameTestHelper helper) {
        passSigns(helper, new String[][] {
                {"[+train]", "eject"}, {"[+train]", "announce", "hello"}, {"[+train]", "title", "hello"}, {"[+train]", "ticket"},
                {"[+train]", "enter 3"}, {"[+train]", "sound", "block.note_block.harp 1 1"}, {"[+train]", "effect", "flame"}, {"[+train]", "beffect", "click1"}
        });
    }

    @GameTest(maxTicks = 100)
    public void signsForMovement(GameTestHelper helper) {
        passSigns(helper, new String[][] {
                {"[+train]", "station", "1", "continue"}, {"[+train]", "wait 2", "1"}, {"[+train]", "blocker"}, {"[+train]", "switcher", "left"},
                {"[+train]", "mutex"}, {"[+train]", "skip 1"}, {"[+train]", "jump", "0/1/0"}, {"[+train]", "teleport", "nowhere"}
        });
    }

    @GameTest(maxTicks = 100)
    public void signsForCarts(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 1, 7), Blocks.CHEST);
        passSigns(helper, new String[][] {
                {"[+cart]", "blockchanger", "stone"}, {"[+cart]", "collect", "chest"}, {"[+train]", "destination", "somewhere", "elsewhere"}, {"[+train]", "property", "speedlimit", "0.3"},
                {"[+train]", "flip"}, {"[+train]", "animate", "door"}, {"[+train]", "trigger", "platform"}, {"[+train]", "detector", "zone"}
        });
    }

    @GameTest(maxTicks = 200)
    public void attachmentsOfAllTypes(GameTestHelper helper) {
        Errors.track();
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "attachments", 4, TrainTest.RAIL_Y, 5);
        List<AttachmentType> types = AttachmentTypeRegistry.instance().all();
        helper.assertTrue(types.size() >= 11, "There must be attachments, got " + types.size());
        MinecartGroup group = TrainTest.spawn(helper, "m", 3, 2, 0.02);
        int ticks = 5;
        for (AttachmentType type : types) {
            helper.runAfterDelay(ticks += 4, () -> {
                ConfigurationNode config = new ConfigurationNode();
                AttachmentTypeRegistry.instance().toDefaultConfig(config, type);
                ConfigurationNode root = new ConfigurationNode();
                root.set("type", "EMPTY");
                root.getNodeList("attachments");
                root.setNodeList("attachments", List.of(config));
                group.head().getProperties().getModel().update(root);
            });
        }
        helper.runAfterDelay(ticks + 10, () -> {
            group.destroy();
            player.close();
            Errors.assertNone(helper);
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void textDialogWorks(GameTestHelper helper) {
        Errors.track();
        TestPlayer player = new TestPlayer(helper, "writer", 4, TrainTest.RAIL_Y, 5);
        InputDialogAnvil dialog = new InputDialogAnvil(TrainCarts.plugin, player.bukkit());
        helper.runAfterDelay(3, dialog::open);
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(player.handle.containerMenu instanceof AnvilMenu, "The dialog must be open");
            helper.assertTrue(!player.packets(ClientboundOpenScreenPacket.class).isEmpty(), "The dialog must be sent");
            player.handle.connection.handleRenameItem(new ServerboundRenameItemPacket("typed"));
        });
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(dialog.getText().equals("typed"), "The text must be received, is " + dialog.getText());
            dialog.close();
        });
        helper.runAfterDelay(16, () -> {
            helper.assertTrue(player.handle.containerMenu == player.handle.inventoryMenu, "The dialog must be closed");
            player.close();
            Errors.assertNone(helper);
            helper.succeed();
        });
    }

    // Some of these change trains of other tests, so they are not run together
    @GameTest(maxTicks = 400, environment = "traincarts-gametest:commands")
    public void commands(GameTestHelper helper) {
        Errors.track();
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "commander", 4, TrainTest.RAIL_Y, 5);
        var server = helper.getLevel().getServer();
        server.getPlayerList().op(player.handle.nameAndId());
        MinecartGroup group = TrainTest.spawn(helper, "msp", 1, 2, 0.0);
        TrainCarts.plugin.getPlayer(player.bukkit()).editMember(group.head());
        String[] commands = """
                train; train version; train info; train status; train list; train list destinations; train list tickets
                train tags; train tags add a b; train tags remove a; train tags clear; train displayname Test; train displayname; train name renamed
                train destination; train destination x; train destination none; train route; train route set a b; train route clear; train reroute
                train banking; train banking 1 2; train banking smoothness 5; train collision; train collision mobs push; train collision player default; train collision block cancel
                train speedlimit; train speedlimit 0.5; train speedlimit 20km/h; train gravity 1.0; train friction 1.0; train slowdown; train slowdown false; train slowdown all
                train keepchunksloaded; train keepchunksloaded true; train keepchunksloaded false; train soundenabled false; train soundenabled true
                train owners; train claim; train owners clear; train invincible true; train invincible false; train pickup true; train pickup false
                train playerenter; train playerenter true; train playerexit true; train exit; train exit offset 1 0 0; train entermessage hi; train manualmovement player true
                train wait distance 5; train wait delay 1; train wait acceleration 1; train breakblocks; train breakblocks add stone; train breakblocks clear; train viewdistance 32; train viewdistance reset
                train trackingrange 64; train trackingrange reset; train realtime true; train realtime false; train locate; train locate stop; train animation; train animate door --speed 1.0
                train enter; train eject; train flip; train launch 0.1; train launch 2 0.1; train teleport; train edit; train debug rails; train debug destinations; train debug railtracker
                train debug mutex; train debug event vehicle_enter; train debug fix signs; train debug wheeltracker; train debug display; train debug distance; train tick; train tick disable; train tick 2; train tick enable
                cart; cart info; cart tags; cart tags add x; cart destination x; cart displayedblock clear; cart displayedblock type stone; cart displayedblock offset 5; cart displayedblock offset reset; cart locate; cart owners; cart pickup true; cart exit
                cart enter; cart eject; cart route; cart invincible true; cart viewdistance; cart teleport; cart launch 0.1
                train save testtrain; savedtrain; savedtrain list; savedtrain testtrain info; savedtrain testtrain copy testcopy; savedtrain testcopy rename testother; savedtrain testother reverse; savedtrain testother spawnlimit 5; savedtrain testother claim; savedtrain testother delete
                train chest testtrain; train chest lock; train chest unlock; train chest name crate; train chest speed 0.2; train chest clear
                train ticket create testticket; train ticket maxuses 5; train ticket destination x; train ticket give testticket commander; train ticket list; train ticket background; train ticket remove
                train model; train model config list; train model search; train attachments; train menu; train globalconfig save; train globalconfig reload; train route save r; train route load r
                savedtrain testtrain spawn; train destroy; savedtrain testtrain delete; help; train help; cart help
                """.trim().split("\\s*[;\\n]\\s*");
        int ticks = 5;
        for (String command : commands) {
            helper.runAfterDelay(ticks += 1, () -> {
                if (!group.isEmpty()) {
                    TrainCarts.plugin.getPlayer(player.bukkit()).editMember(group.head());
                }
                System.out.println("COMMAND " + command);
                server.getCommands().performPrefixedCommand(player.handle.createCommandSourceStack(), command);
                player.packets(net.minecraft.network.protocol.game.ClientboundSystemChatPacket.class).forEach(p -> System.out.println("   > " + p.content().getString().replace("\n", " / ")));
                player.packets().clear();
            });
        }
        helper.runAfterDelay(ticks + 10, () -> {
            server.getPlayerList().deop(player.handle.nameAndId());
            player.close();
            removeTrains(helper);
            Errors.assertNone(helper);
            helper.succeed();
        });
    }
}
