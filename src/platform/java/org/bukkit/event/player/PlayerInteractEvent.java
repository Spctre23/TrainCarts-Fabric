package org.bukkit.event.player;

import org.bukkit.event.Cancellable;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class PlayerInteractEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    protected ItemStack item;
    protected Action action;
    protected Block blockClicked;
    protected BlockFace blockFace;
    private final EquipmentSlot hand;
    private Result useClickedBlock;
    private Result useItemInHand = Result.DEFAULT;

    public PlayerInteractEvent(Player who, Action action, ItemStack item, Block clickedBlock, BlockFace clickedFace, EquipmentSlot hand) {
        super(who);
        this.action = action;
        this.item = item;
        this.blockClicked = clickedBlock;
        this.blockFace = clickedFace;
        this.hand = hand;
        this.useClickedBlock = clickedBlock == null ? Result.DENY : Result.ALLOW;
    }

    public Action getAction() {
        return action;
    }

    /** Whether using the clicked block is denied. This is always the case when clicking air. */
    @Override
    public boolean isCancelled() {
        return useInteractedBlock() == Result.DENY;
    }

    @Override
    public void setCancelled(boolean cancel) {
        setUseInteractedBlock(cancel ? Result.DENY : useInteractedBlock() == Result.DENY ? Result.DEFAULT : useInteractedBlock());
        setUseItemInHand(cancel ? Result.DENY : useItemInHand() == Result.DENY ? Result.DEFAULT : useItemInHand());
    }

    public ItemStack getItem() {
        return item;
    }

    public Material getMaterial() {
        return hasItem() ? item.getType() : Material.AIR;
    }

    public boolean hasBlock() {
        return blockClicked != null;
    }

    public boolean hasItem() {
        return item != null;
    }

    public Block getClickedBlock() {
        return blockClicked;
    }

    public BlockFace getBlockFace() {
        return blockFace;
    }

    public Result useInteractedBlock() {
        return useClickedBlock;
    }

    public void setUseInteractedBlock(Result useInteractedBlock) {
        this.useClickedBlock = useInteractedBlock;
    }

    public Result useItemInHand() {
        return useItemInHand;
    }

    public void setUseItemInHand(Result useItemInHand) {
        this.useItemInHand = useItemInHand;
    }

    public EquipmentSlot getHand() {
        return hand;
    }
}
