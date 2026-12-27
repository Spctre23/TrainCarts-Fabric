package com.bergerkiller.bukkit.tc.fabric.test;

import com.bergerkiller.bukkit.tc.TrainCarts;
import com.bergerkiller.bukkit.tc.controller.MinecartGroup;
import com.bergerkiller.bukkit.tc.controller.MinecartGroupStore;
import com.bergerkiller.bukkit.tc.controller.MinecartMember;
import com.bergerkiller.bukkit.tc.controller.spawnable.SpawnableGroup;
import com.bergerkiller.bukkit.tc.properties.TrainProperties;
import com.bergerkiller.bukkit.tc.properties.TrainPropertiesStore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.util.Vector;

/** Trains on tracks, and the signs below them */
public class TrainTest {
    static final int RAIL_Y = 3;

    /** Places a straight track along the x-axis */
    static void placeTrack(GameTestHelper helper, int z) {
        for (int x = 0; x < 8; x++) {
            helper.setBlock(new BlockPos(x, RAIL_Y - 1, z), Blocks.STONE);
            helper.setBlock(new BlockPos(x, RAIL_Y, z), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST));
        }
    }

    /** Spawns a train on the track that is moving in the direction of +x */
    static MinecartGroup spawn(GameTestHelper helper, String types, int x, int z, double speed) {
        BlockPos pos = helper.absolutePos(new BlockPos(x, RAIL_Y, z));
        SpawnableGroup spawnable = SpawnableGroup.parse(TrainCarts.plugin, types);
        Location start = new Location(CraftWorld.of(helper.getLevel()), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        SpawnableGroup.SpawnLocationList locations = spawnable.findSpawnLocations(start, new Vector(1, 0, 0), SpawnableGroup.SpawnMode.DEFAULT);
        helper.assertTrue(locations != null, "There must be space for the train");
        MinecartGroup group = MinecartGroupStore.spawn(spawnable, locations, speed);
        helper.assertTrue(group != null, "The train must be spawned");
        return group;
    }

    /** Places a sign, attached to the block below the rail */
    static void placeSign(GameTestHelper helper, int x, int z, String... lines) {
        BlockPos pos = new BlockPos(x, RAIL_Y - 2, z);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, Blocks.OAK_SIGN);
        helper.getBlockEntity(pos, SignBlockEntity.class).updateText(text -> {
            SignText.Mutable changed = text.asMutable();
            for (int i = 0; i < lines.length; i++) {
                changed.setLine(i, Component.literal(lines[i]));
            }
            return changed.asImmutable();
        }, SignTextSlot.FRONT);
    }

    static double x(GameTestHelper helper, MinecartMember<?> member) {
        return member.getEntity().getLocation().getX() - helper.absolutePos(BlockPos.ZERO).getX();
    }

    @GameTest(maxTicks = 60)
    public void trainMovesOverTrack(GameTestHelper helper) {
        placeTrack(helper, 2);
        MinecartGroup group = spawn(helper, "mm", 2, 2, 0.1);
        helper.assertTrue(group.size() == 2, "The train must have two carts");
        double start = x(helper, group.head());
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(group.isValid(), "The train must still exist");
            helper.assertTrue(x(helper, group.head()) > start + 1.0, "The train must have moved from " + start + " to +x, is at " + x(helper, group.head()));
            helper.assertTrue(Math.abs(group.get(0).getEntity().getLocation().distance(group.get(1).getEntity().getLocation()) - 1.5) < 0.6, "The carts must stay together");
            group.destroy();
        });
        helper.runAfterDelay(22, () -> {
            helper.assertTrue(helper.getEntities(net.minecraft.world.entity.EntityTypes.MINECART).isEmpty(), "The carts must be removed");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 80)
    public void launchSignLaunchesTrain(GameTestHelper helper) {
        placeTrack(helper, 2);
        placeSign(helper, 3, 2, "[+train]", "launch 2", "0.3");
        MinecartGroup[] train = {null};
        helper.runAfterDelay(5, () -> train[0] = spawn(helper, "m", 1, 2, 0.05));
        helper.runAfterDelay(55, () -> {
            MinecartGroup group = train[0];
            helper.assertTrue(group.isValid(), "The train must still exist");
            double speed = group.head().getRealSpeed();
            helper.assertTrue(speed > 0.15 || x(helper, group.head()) > 6.0, "The train must be launched, speed " + speed + " x " + x(helper, group.head()));
            group.destroy();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 80)
    public void destroySignDestroysTrain(GameTestHelper helper) {
        placeTrack(helper, 2);
        placeSign(helper, 4, 2, "[+train]", "destroy");
        MinecartGroup[] train = {null};
        helper.runAfterDelay(2, () -> train[0] = spawn(helper, "mpt", 0, 2, 0.2));
        helper.runAfterDelay(52, () -> {
            MinecartGroup group = train[0];
            helper.assertTrue(!group.isValid(), "The train must be destroyed");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 80)
    public void propertySignChangesProperties(GameTestHelper helper) {
        placeTrack(helper, 2);
        placeSign(helper, 4, 2, "[+train]", "property", "addtag", "tested");
        MinecartGroup[] train = {null};
        helper.runAfterDelay(2, () -> train[0] = spawn(helper, "m", 1, 2, 0.2));
        helper.runAfterDelay(32, () -> {
            MinecartGroup group = train[0];
            helper.assertTrue(group.isValid() && group.getProperties().matchTag("tested"), "The train must have the tag");
            group.destroy();
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void playerPlacesAndRidesMinecart(GameTestHelper helper) {
        placeTrack(helper, 2);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        BlockPos rail = helper.absolutePos(new BlockPos(3, RAIL_Y, 2));
        player.snapTo(rail.getX() + 0.5, rail.getY(), rail.getZ() + 2.5);
        ItemStack item = new ItemStack(Items.MINECART);
        player.setItemInHand(InteractionHand.MAIN_HAND, item);
        player.gameMode.useItemOn(player, helper.getLevel(), item, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(rail), Direction.UP, rail, false));
        helper.runAfterDelay(5, () -> {
            var carts = helper.getEntities(net.minecraft.world.entity.EntityTypes.MINECART);
            helper.assertTrue(carts.size() == 1, "The minecart must be placed");
            AbstractMinecart cart = carts.get(0);
            MinecartMember<?> member = com.bergerkiller.bukkit.tc.controller.MinecartMemberStore.getFromUID(cart.getUUID());
            helper.assertTrue(member != null, "The minecart must be a train");
            helper.assertTrue(player.startRiding(cart), "The player must be able to enter");
        });
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(player.getVehicle() instanceof AbstractMinecart, "The player must still be in the cart");
            MinecartMember<?> member = com.bergerkiller.bukkit.tc.controller.MinecartMemberStore.getFromUID(player.getVehicle().getUUID());
            helper.assertTrue(member.getEntity().getPlayerPassengers().size() == 1, "The train must have a player passenger");
            player.stopRiding();
            member.getGroup().destroy();
            helper.getLevel().getServer().getPlayerList().remove(player);
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void commandsWork(GameTestHelper helper) throws Exception {
        placeTrack(helper, 2);
        MinecartGroup group = spawn(helper, "m", 3, 2, 0.0);
        TrainProperties properties = group.getProperties();
        String name = properties.getTrainName();
        var server = helper.getLevel().getServer();
        var source = server.createCommandSourceStack();
        var suggestions = server.getCommands().getDispatcher().getCompletionSuggestions(
                server.getCommands().getDispatcher().parse("train la", source)).get().getList();
        helper.assertTrue(suggestions.stream().anyMatch(s -> s.getText().equals("launch")), "Must suggest 'launch', got " + suggestions);
        server.getCommands().performPrefixedCommand(source, "train tags add tested --train " + name);
        server.getCommands().performPrefixedCommand(source, "train launch 0.2 --train " + name);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(properties.matchTag("tested"), "The tag must be added, has " + properties.getTags());
            server.getCommands().performPrefixedCommand(source, "train destroy --train " + name);
        });
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(!group.isValid(), "The train must be destroyed");
            // Another train can have been given the same name since
            helper.assertTrue(TrainPropertiesStore.get(name) != properties, "The properties must be removed");
            helper.succeed();
        });
    }
}
