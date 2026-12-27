package org.bukkit.craftbukkit.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.bergerkiller.bukkit.tc.fabric.PluginChannels;
import com.mojang.datafixers.util.Pair;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class CraftPlayer extends CraftHumanEntity implements Player {

    public CraftPlayer(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    @Override
    public ServerPlayer getHandle() {
        return (ServerPlayer) entity;
    }

    @Override
    public CommandSourceStack getCommandSource() {
        return getHandle().createCommandSourceStack();
    }

    private void send(Packet<?> packet) {
        if (getHandle().connection != null) {
            getHandle().connection.send(packet);
        }
    }

    @Override
    public void sendMessage(String message) {
        if (getHandle().connection != null) {
            getHandle().sendSystemMessage(CraftChatMessage.fromStringOrEmpty(message));
        }
    }

    /** Fires the teleport event, which can cancel or change the teleport */
    @Override
    public boolean teleport(Location location, TeleportCause cause) {
        ServerPlayer player = getHandle();
        if (player.isRemoved() || player.isVehicle() || player.connection == null || player.hasDisconnected()) {
            return false;
        }
        CraftWorld world = location.getWorld() == null ? (CraftWorld) getWorld() : (CraftWorld) location.getWorld();
        TeleportTransition transition = new TeleportTransition(world.getHandle(), new Vec3(location.getX(), location.getY(), location.getZ()),
                Vec3.ZERO, location.getYaw(), location.getPitch(), TeleportTransition.DO_NOTHING);
        return CraftEventFactory.withTeleportCause(cause, () -> player.teleport(transition)) != null;
    }

    @Override
    public boolean isOnline() {
        return server.getHandle().getPlayer(getUniqueId()) == getHandle();
    }

    @Override
    public boolean hasPlayedBefore() {
        return server.getOfflinePlayer(getUniqueId()) != null
                && new org.bukkit.craftbukkit.CraftOfflinePlayer(server, getUniqueId(), getName()).hasPlayedBefore();
    }

    @Override
    public Player getPlayer() {
        return this;
    }

    @Override
    public String getDisplayName() {
        return getName();
    }

    @Override
    public String getPlayerListName() {
        Component name = getHandle().getTabListDisplayName();
        return name == null ? getName() : CraftChatMessage.fromComponent(name);
    }

    @Override
    public boolean isSneaking() {
        return entity.isShiftKeyDown();
    }

    @Override
    public void setSneaking(boolean sneak) {
        entity.setShiftKeyDown(sneak);
    }

    @Override
    public boolean isSprinting() {
        return entity.isSprinting();
    }

    @Override
    public void setSprinting(boolean sprinting) {
        entity.setSprinting(sprinting);
    }

    @Override
    public boolean getAllowFlight() {
        return getHandle().getAbilities().mayfly;
    }

    @Override
    public void setAllowFlight(boolean flight) {
        if (isFlying() && !flight) {
            getHandle().getAbilities().flying = false;
        }
        getHandle().getAbilities().mayfly = flight;
        getHandle().onUpdateAbilities();
    }

    @Override
    public boolean isFlying() {
        return getHandle().getAbilities().flying;
    }

    @Override
    public void setFlying(boolean value) {
        if (value && !getAllowFlight()) {
            throw new IllegalArgumentException("Player is not allowed to fly");
        }
        getHandle().getAbilities().flying = value;
        getHandle().onUpdateAbilities();
    }

    @Override
    public float getFlySpeed() {
        return getHandle().getAbilities().getFlyingSpeed() * 2.0f;
    }

    @Override
    public float getWalkSpeed() {
        return getHandle().getAbilities().getWalkingSpeed() * 2.0f;
    }

    @Override
    public boolean canSee(Player player) {
        return true;
    }

    @Override
    public boolean canSee(Entity entity) {
        return true;
    }

    @Override
    public void updateInventory() {
        getHandle().containerMenu.sendAllDataToRemote();
    }

    @Override
    public boolean performCommand(String command) {
        return server.dispatchCommand(this, command);
    }

    @Override
    public void playSound(Location location, Sound sound, float volume, float pitch) {
        send(new ClientboundSoundPacket(CraftSound.bukkitToMinecraftHolder(sound), SoundSource.MASTER,
                location.getX(), location.getY(), location.getZ(), volume, pitch, getHandle().getRandom().nextLong()));
    }

    @Override
    public void playEffect(Location loc, Effect effect, int data) {
        send(new ClientboundLevelEventPacket(effect.getId(), new BlockPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()), data, false));
    }

    @Override
    public void sendSignChange(Location loc, String[] lines) {
        BlockPos pos = new BlockPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        BlockState state = getHandle().level().getBlockState(pos);
        SignBlockEntity sign = state.hasBlockEntity() && getHandle().level().getBlockEntity(pos) instanceof SignBlockEntity current
                ? (SignBlockEntity) current.getType().create(pos, state)
                : new SignBlockEntity(pos, net.minecraft.world.level.block.Blocks.OAK_SIGN.defaultBlockState());
        // Changing the text notifies the level. This sign is not part of it, so nothing is actually updated.
        sign.setLevel(getHandle().level());
        SignText.Mutable text = sign.getText(SignTextSlot.FRONT).asMutable();
        for (int i = 0; i < SignText.LINES; i++) {
            text.setLine(i, lines == null || i >= lines.length ? Component.empty() : CraftChatMessage.fromStringOrEmpty(lines[i]));
        }
        sign.setText(text.asImmutable(), SignTextSlot.FRONT);
        send(ClientboundBlockEntityDataPacket.create(sign, (blockEntity, registries) -> sign.getUpdateTag(server.getServer().registryAccess())));
    }

    @Override
    public void sendEquipmentChange(LivingEntity entity, EquipmentSlot slot, ItemStack item) {
        send(new ClientboundSetEquipmentPacket(entity.getEntityId(), List.of(Pair.of(CraftEquipmentSlot.getNMS(slot), CraftItemStack.asNMSCopy(item)))));
    }

    @Override
    public void sendTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
        if (title != null) {
            send(new ClientboundSetTitleTextPacket(CraftChatMessage.fromStringOrEmpty(title)));
        }
        if (subtitle != null) {
            send(new ClientboundSetSubtitleTextPacket(CraftChatMessage.fromStringOrEmpty(subtitle)));
        }
    }

    @Override
    public Set<String> getListeningPluginChannels() {
        return PluginChannels.getListeningChannels(getHandle());
    }

    @Override
    public void sendPluginMessage(Plugin source, String channel, byte[] message) {
        PluginChannels.send(getHandle(), channel, message);
    }

    @Override
    public int getLevel() {
        return getHandle().experienceLevel;
    }
}
