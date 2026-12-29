package com.bergerkiller.bukkit.tc.fabric.test;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipFile;

import com.bergerkiller.bukkit.common.Common;
import com.bergerkiller.bukkit.common.bases.IntVector3;
import com.bergerkiller.bukkit.common.protocol.CommonPacket;
import com.bergerkiller.bukkit.common.protocol.PacketBlockStateChangeListener;
import com.bergerkiller.bukkit.common.wrappers.ChatText;
import com.bergerkiller.mountiplex.reflection.declarations.Template;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;

/** BKCommonLib binds to the Minecraft server when members are first used. This binds all of them. */
public class TemplateTest {
    @GameTest(maxTicks = 1200)
    public void allTemplatesAreAvailable(GameTestHelper helper) throws Exception {
        List<String> failed = new ArrayList<>();
        File jar = new File(Common.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        try (ZipFile zip = new ZipFile(jar)) {
            for (String name : zip.stream().map(e -> e.getName()).filter(n -> n.startsWith("com/bergerkiller/generated/") && n.endsWith("Handle.class")).toList()) {
                String className = name.replace('/', '.').substring(0, name.length() - ".class".length());
                try {
                    for (Field field : Class.forName(className).getDeclaredFields()) {
                        if (field.getName().equals("T") && Modifier.isStatic(field.getModifiers())) {
                            Template.Class<?> template = (Template.Class<?>) field.get(null);
                            if (template.isAvailable()) {
                                template.forceInitialization();
                            }
                        }
                    }
                } catch (Throwable t) {
                    System.out.println("TEMPLATE FAILED " + className + ": " + t);
                    failed.add(className);
                }
            }
        }
        helper.assertTrue(failed.isEmpty(), "Templates that failed to initialize: " + failed);
        helper.succeed();
    }

    /** Signs of other mods can have colors */
    @GameTest
    public void styledTextIsRead(GameTestHelper helper) {
        Component text = Component.literal("a").withStyle(ChatFormatting.RED).append(Component.literal("b").withStyle(ChatFormatting.BLUE));
        String message = ChatText.fromComponent(text).getMessage();
        helper.assertTrue(message.equals("\u00a7ca\u00a79b"), "Colors must be read, got " + message);
        helper.succeed();
    }

    /** The position of these is packed in a byte */
    @GameTest
    public void chunkPacketHasBlockEntityPositions(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TestPlayer player = new TestPlayer(helper, "chunkviewer", 4, 3, 4);
        ChunkPos chunkPos = new ChunkPos((helper.absolutePos(BlockPos.ZERO).getX() >> 4) + 60, 60);
        LevelChunk chunk = level.getChunk(chunkPos.x(), chunkPos.z());
        Set<IntVector3> expected = new HashSet<>();
        for (int i = 0; i < 16; i++) {
            BlockPos pos = chunkPos.getBlockAt(i, 100 + i, 15 - i);
            level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
            expected.add(new IntVector3(pos.getX(), pos.getY(), pos.getZ()));
        }
        Set<IntVector3> positions = new HashSet<>();
        PacketBlockStateChangeListener.process(player.bukkit(), new CommonPacket(new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null)),
                (p, change) -> positions.add(change.getPosition()));
        player.close();
        helper.assertTrue(positions.equals(expected), "Positions must be " + expected + " but are " + positions);
        helper.succeed();
    }
}
