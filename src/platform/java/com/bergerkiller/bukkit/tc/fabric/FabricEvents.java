package com.bergerkiller.bukkit.tc.fabric;

import com.bergerkiller.bukkit.tc.fabric.bridge.ChunkCacheBridge;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftChunk;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;

/** Fires Bukkit events for the events of Fabric API */
public final class FabricEvents {
    // Player that last right-clicked a block, to detect that the same click is then used for the item
    private static ServerPlayer lastUseBlockPlayer;
    private static InteractionHand lastUseBlockHand;
    private static int lastUseBlockTick;
    private static boolean lastUseBlockItemAllowed;

    private FabricEvents() {
    }

    private static void call(Event event) {
        Bukkit.getPluginManager().callEvent(event);
    }

    private static Player bukkit(ServerPlayer player) {
        return (Player) CraftWorld.toBukkit(player);
    }

    private static boolean active() {
        return Bukkit.getServer() != null;
    }

    static void init() {
        ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE.register((level, chunk, oldStatus, newStatus) -> {
            boolean wasLoaded = oldStatus.isOrAfter(FullChunkStatus.FULL);
            boolean isLoaded = newStatus.isOrAfter(FullChunkStatus.FULL);
            if (active() && wasLoaded != isLoaded) {
                ((ChunkCacheBridge) level.getChunkSource()).traincarts$runWithChunk(chunk, () ->
                        call(isLoaded ? new ChunkLoadEvent(new CraftChunk(chunk), false) : new ChunkUnloadEvent(new CraftChunk(chunk))));
            }
        });

        ServerLevelEvents.LOAD.register((server, level) -> {
            if (active()) {
                call(new WorldInitEvent(CraftWorld.of(level)));
                call(new WorldLoadEvent(CraftWorld.of(level)));
            }
        });
        ServerLevelEvents.UNLOAD.register((server, level) -> {
            if (active()) {
                call(new WorldUnloadEvent(CraftWorld.of(level)));
            }
        });

        ServerPlayerEvents.JOIN.register(player -> {
            if (active()) {
                call(new PlayerJoinEvent(bukkit(player)));
            }
        });
        ServerPlayerEvents.LEAVE.register(player -> {
            if (active()) {
                call(new PlayerQuitEvent(bukkit(player)));
            }
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (active()) {
                call(new PlayerRespawnEvent(bukkit(newPlayer), bukkit(newPlayer).getLocation()));
                if (oldPlayer.level() != newPlayer.level()) {
                    call(new PlayerChangedWorldEvent(bukkit(newPlayer), CraftWorld.of(oldPlayer.level())));
                }
            }
        });
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            if (active()) {
                call(new PlayerChangedWorldEvent(bukkit(player), CraftWorld.of(origin)));
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(CraftEventFactory::entityDamage);

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) ->
                !(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)
                        || CraftEventFactory.blockBreak(serverLevel, pos, serverPlayer));

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            PlayerInteractEvent event = CraftEventFactory.playerInteract(serverPlayer, Action.LEFT_CLICK_BLOCK, pos, direction, hand);
            return event != null && event.useInteractedBlock() == Event.Result.DENY ? InteractionResult.FAIL : InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) {
                return InteractionResult.PASS;
            }
            PlayerInteractEvent event = CraftEventFactory.playerInteract(serverPlayer, Action.RIGHT_CLICK_BLOCK, hit.getBlockPos(), hit.getDirection(), hand);
            if (event == null) {
                return InteractionResult.PASS;
            }

            lastUseBlockPlayer = serverPlayer;
            lastUseBlockHand = hand;
            lastUseBlockTick = serverPlayer.level().getServer().getTickCount();
            lastUseBlockItemAllowed = event.useItemInHand() != Event.Result.DENY;

            if (event.useInteractedBlock() != Event.Result.DENY) {
                return InteractionResult.PASS;
            }
            InteractionResult result = InteractionResult.PASS;
            if (lastUseBlockItemAllowed && !serverPlayer.getItemInHand(hand).isEmpty()) {
                result = serverPlayer.getItemInHand(hand).useOn(new UseOnContext(player, hand, hit));
            }
            serverPlayer.containerMenu.sendAllDataToRemote();
            return result == InteractionResult.PASS ? InteractionResult.FAIL : result;
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) {
                return InteractionResult.PASS;
            }

            // The client first uses the item on the block, and then the item by itself. That is a single event.
            boolean allowed;
            if (lastUseBlockPlayer == serverPlayer && lastUseBlockHand == hand
                    && serverPlayer.level().getServer().getTickCount() - lastUseBlockTick <= 1) {
                allowed = lastUseBlockItemAllowed;
            } else {
                PlayerInteractEvent event = CraftEventFactory.playerInteract(serverPlayer, Action.RIGHT_CLICK_AIR, null, null, hand);
                allowed = event == null || event.useItemInHand() != Event.Result.DENY;
            }
            lastUseBlockPlayer = null;
            if (allowed) {
                return InteractionResult.PASS;
            }
            serverPlayer.containerMenu.sendAllDataToRemote();
            return InteractionResult.FAIL;
        });
    }

    /** Called when the player swings the arm. This is a click in the air if nothing is in reach. */
    public static void onPunch(ServerPlayer player) {
        if (!active() || player.isSpectator()) {
            return;
        }
        HitResult blockHit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (blockHit.getType() != HitResult.Type.MISS) {
            return;
        }
        double range = player.entityInteractionRange();
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(player.getViewVector(1.0F).scale(range));
        if (ProjectileUtil.getEntityHitResult(player, from, to, player.getBoundingBox().inflate(range), Entity::isPickable, range * range) == null) {
            CraftEventFactory.playerInteract(player, Action.LEFT_CLICK_AIR, null, null, InteractionHand.MAIN_HAND);
        }
    }

    static void clear() {
        lastUseBlockPlayer = null;
    }
}
