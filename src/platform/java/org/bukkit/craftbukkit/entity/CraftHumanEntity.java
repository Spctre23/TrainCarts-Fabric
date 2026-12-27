package org.bukkit.craftbukkit.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.GameType;
import com.bergerkiller.bukkit.tc.fabric.bridge.MenuBridge;
import org.bukkit.GameMode;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryCustom;
import org.bukkit.craftbukkit.inventory.CraftInventoryPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.inventory.PlayerInventory;

public class CraftHumanEntity extends CraftLivingEntity implements HumanEntity {

    public CraftHumanEntity(CraftServer server, net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.player.Player getHandle() {
        return (net.minecraft.world.entity.player.Player) entity;
    }

    @Override
    public String getName() {
        return getHandle().getScoreboardName();
    }

    @Override
    public PlayerInventory getInventory() {
        return new CraftInventoryPlayer(getHandle().getInventory());
    }

    @Override
    public MainHand getMainHand() {
        return getHandle().getMainArm() == HumanoidArm.LEFT ? MainHand.LEFT : MainHand.RIGHT;
    }

    @Override
    public InventoryView getOpenInventory() {
        return ((MenuBridge) getHandle().containerMenu).getBukkitView();
    }

    @Override
    public InventoryView openInventory(Inventory inventory) {
        if (!(getHandle() instanceof ServerPlayer player) || !(inventory instanceof CraftInventory craftInventory)) {
            return null;
        }
        Container container = craftInventory.getInventory();
        MenuProvider provider;
        if (container instanceof MenuProvider containerMenu && !(inventory instanceof CraftInventoryCustom)) {
            provider = containerMenu;
        } else {
            int rows = Math.min(6, Math.max(1, (container.getContainerSize() + 8) / 9));
            if (container.getContainerSize() != rows * 9) {
                return null;
            }
            MenuType<?> type = switch (rows) {
                case 1 -> MenuType.GENERIC_9x1;
                case 2 -> MenuType.GENERIC_9x2;
                case 3 -> MenuType.GENERIC_9x3;
                case 4 -> MenuType.GENERIC_9x4;
                case 5 -> MenuType.GENERIC_9x5;
                default -> MenuType.GENERIC_9x6;
            };
            Component title = inventory instanceof CraftInventoryCustom custom ? CraftChatMessage.fromStringOrEmpty(custom.getTitle())
                    : Component.translatable("container.chestDouble");
            provider = new SimpleMenuProvider((id, playerInventory, p) -> new ChestMenu(type, id, playerInventory, container, rows), title);
        }
        return player.openMenu(provider).isPresent() ? getOpenInventory() : null;
    }

    @Override
    public void closeInventory() {
        ((net.minecraft.server.level.ServerPlayer) getHandle()).closeContainer();
    }

    @Override
    public ItemStack getItemOnCursor() {
        return CraftItemStack.asCraftMirror(getHandle().containerMenu.getCarried());
    }

    @Override
    public void setItemOnCursor(ItemStack item) {
        getHandle().containerMenu.setCarried(CraftItemStack.asNMSCopy(item));
    }

    @Override
    public GameMode getGameMode() {
        return getHandle() instanceof ServerPlayer player ? GameMode.valueOf(player.gameMode().name()) : GameMode.SURVIVAL;
    }

    @Override
    public void setGameMode(GameMode mode) {
        if (getHandle() instanceof ServerPlayer player) {
            player.setGameMode(GameType.valueOf(mode.name()));
        }
    }

    @Override
    public boolean isOp() {
        return server.getHandle().isOp(getHandle().nameAndId());
    }

    @Override
    public void setOp(boolean value) {
        if (value) {
            server.getHandle().op(getHandle().nameAndId());
        } else {
            server.getHandle().deop(getHandle().nameAndId());
        }
    }
}
