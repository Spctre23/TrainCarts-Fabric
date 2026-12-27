package com.bergerkiller.bukkit.tc.fabric.test;

import java.util.List;

import com.bergerkiller.bukkit.common.map.MapDisplay;
import com.bergerkiller.bukkit.common.utils.PlayerUtil;
import com.bergerkiller.bukkit.tc.TrainCarts;
import com.bergerkiller.bukkit.tc.attachments.ui.AttachmentEditor;
import com.bergerkiller.bukkit.tc.controller.MinecartGroup;
import com.bergerkiller.bukkit.tc.controller.MinecartGroupStore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** What players see and do */
public class PlayerTest {

    @GameTest(maxTicks = 60)
    public void trainIsShownToPlayer(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "viewer", 4, TrainTest.RAIL_Y, 5);
        MinecartGroup[] train = {null};
        helper.runAfterDelay(5, () -> train[0] = TrainTest.spawn(helper, "ms", 3, 2, 0.0));
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(!player.packets(ClientboundCommandsPacket.class).isEmpty(), "Commands must be sent");
            List<ClientboundAddEntityPacket> added = player.packets(ClientboundAddEntityPacket.class);
            helper.assertTrue(added.size() >= 2, "Both carts must be spawned for the player, got " + added.size());
            train[0].destroy();
        });
        helper.runAfterDelay(20, () -> {
            int removed = player.packets(ClientboundRemoveEntitiesPacket.class).stream().mapToInt(p -> p.entityIds().size()).sum();
            helper.assertTrue(removed >= 2, "Both carts must be removed for the player, got " + removed);
            player.close();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 40)
    public void signNeedsPermission(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "visitor", 4, 0, 4);
        helper.setBlock(new BlockPos(4, 0, 2), Blocks.STONE);
        BlockPos sign = helper.absolutePos(new BlockPos(4, 1, 2));
        helper.runAfterDelay(2, () -> placeSign(helper, player, sign, "[+train]", "destroy"));
        helper.runAfterDelay(8, () -> {
            helper.assertTrue(!(helper.getLevel().getBlockEntity(sign) instanceof SignBlockEntity entity)
                    || entity.getText(SignTextSlot.FRONT).getMessages(false).get(1).getString().isEmpty(), "The sign must be refused");
            player.close();
            helper.succeed();
        });
    }

    private static void placeSign(GameTestHelper helper, TestPlayer player, BlockPos sign, String line1, String line2) {
        ItemStack item = new ItemStack(Items.OAK_SIGN);
        player.handle.setItemInHand(InteractionHand.MAIN_HAND, item);
        player.handle.gameMode.useItemOn(player.handle, helper.getLevel(), item, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(sign.below()).add(0, 0.5, 0), Direction.UP, sign.below(), false));
        helper.assertTrue(helper.getLevel().getBlockEntity(sign) instanceof SignBlockEntity, "The sign must be placed");
        player.handle.connection.handleSignUpdate(new ServerboundSignUpdatePacket(sign, List.of(line1, line2, "", ""), SignTextSlot.FRONT));
    }

    @GameTest(maxTicks = 100)
    public void signWrittenByPlayerWorks(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "builder", 4, 0, 4);
        helper.setBlock(new BlockPos(4, 0, 2), Blocks.STONE);
        BlockPos sign = helper.absolutePos(new BlockPos(4, 1, 2));
        MinecartGroup group = TrainTest.spawn(helper, "m", 0, 2, 0.0);
        helper.runAfterDelay(5, () -> {
            helper.getLevel().getServer().getPlayerList().op(player.handle.nameAndId());
            placeSign(helper, player, sign, "[+train]", "destroy");
        });
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(group.isValid(), "The train must still exist");
            helper.assertTrue(helper.getBlockEntity(new BlockPos(4, 1, 2), SignBlockEntity.class).getText(SignTextSlot.FRONT)
                    .getMessages(false).get(1).getString().equals("destroy"), "The text must be on the sign");
            group.head().getActions().addActionLaunch(org.bukkit.block.BlockFace.EAST, 1.0, 0.3);
        });
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(!group.isValid(), "The train must be destroyed by the sign, is at x " + (group.isValid() ? TrainTest.x(helper, group.head()) : 0));
            player.close();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void trainIsRestoredAfterUnload(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        MinecartGroup group = TrainTest.spawn(helper, "mm", 3, 2, 0.0);
        group.getProperties().addTags("unloaded");
        String name = group.getProperties().getTrainName();
        helper.runAfterDelay(5, () -> {
            group.unload();
            helper.assertTrue(!group.isValid(), "The train must be unloaded");
            helper.assertTrue(TrainCarts.plugin.getOfflineGroups().contains(name), "The train must be stored");
            TrainCarts.plugin.getOfflineGroups().refresh();
        });
        helper.runAfterDelay(15, () -> {
            MinecartGroup restored = MinecartGroupStore.getGroups().stream().filter(g -> g.getProperties().getTrainName().equals(name)).findFirst().orElse(null);
            helper.assertTrue(restored != null && restored.size() == 2, "The train must be restored");
            helper.assertTrue(restored.getProperties().matchTag("unloaded"), "The train must keep its properties");
            restored.destroy();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void attachmentEditorIsShown(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "editor", 4, TrainTest.RAIL_Y, 5);
        MinecartGroup group = TrainTest.spawn(helper, "m", 3, 2, 0.0);
        TrainCarts.plugin.getPlayer(player.bukkit()).editMember(group.head());
        var server = helper.getLevel().getServer();
        server.getPlayerList().op(player.handle.nameAndId());
        server.getCommands().performPrefixedCommand(player.handle.createCommandSourceStack(), "train attachments");
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(MapDisplay.getHeldDisplay(player.bukkit(), AttachmentEditor.class) != null,
                    "The editor must be held, item is " + player.handle.getMainHandItem());
            helper.assertTrue(!player.packets(ClientboundMapItemDataPacket.class).isEmpty(), "The map must be sent");
            group.destroy();
            server.getPlayerList().deop(player.handle.nameAndId());
            player.close();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void playerBreaksMinecart(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "breaker", 4, TrainTest.RAIL_Y, 4);
        player.handle.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        helper.getLevel().getServer().getPlayerList().op(player.handle.nameAndId());
        MinecartGroup group = TrainTest.spawn(helper, "m", 3, 2, 0.0);
        player.handle.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        helper.runAfterDelay(25, () -> player.handle.attack((net.minecraft.world.entity.Entity) group.head().getEntity().getHandle()));
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(!group.isValid(), "The minecart must be broken");
            helper.assertTrue(player.handle.getInventory().contains(new ItemStack(Items.MINECART))
                    || !helper.getEntities(net.minecraft.world.entity.EntityTypes.ITEM).isEmpty(), "The minecart must be dropped");
            player.close();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void ridingPlayerMovesWithTrain(GameTestHelper helper) {
        TrainTest.placeTrack(helper, 2);
        TestPlayer player = new TestPlayer(helper, "rider", 4, TrainTest.RAIL_Y, 4);
        MinecartGroup group = TrainTest.spawn(helper, "m", 1, 2, 0.0);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(player.handle.interactOn((net.minecraft.world.entity.Entity) group.head().getEntity().getHandle(),
                    InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "The player must be able to click the minecart");
            helper.assertTrue(player.handle.isPassenger(), "The player must be in the minecart");
            group.head().getActions().addActionLaunch(org.bukkit.block.BlockFace.EAST, 1.0, 0.2);
        });
        helper.runAfterDelay(30, () -> {
            double x = player.handle.getX() - helper.absolutePos(BlockPos.ZERO).getX();
            helper.assertTrue(x > 2.5, "The player must have moved, is at x " + x);
            helper.assertTrue(!player.packets(net.minecraft.network.protocol.game.ClientboundSetPassengersPacket.class).isEmpty(), "The player must be shown in a seat");
            group.destroy();
            helper.assertTrue(!player.handle.isPassenger(), "The player must be out of the minecart");
            player.close();
            helper.succeed();
        });
    }
}
