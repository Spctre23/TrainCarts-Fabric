package org.bukkit.event.inventory;

public enum InventoryType {
    CHEST(27, "Chest"), DISPENSER(9, "Dispenser"), DROPPER(9, "Dropper"), FURNACE(3, "Furnace"), WORKBENCH(10, "Crafting"),
    CRAFTING(5, "Crafting"), ENCHANTING(2, "Enchanting"), BREWING(5, "Brewing"), PLAYER(41, "Player"), CREATIVE(9, "Creative"),
    MERCHANT(3, "Villager"), ENDER_CHEST(27, "Ender Chest"), ANVIL(3, "Repairing"), SMITHING(4, "Upgrade Gear"),
    BEACON(1, "container.beacon"), HOPPER(5, "Item Hopper"), SHULKER_BOX(27, "Shulker Box"), BARREL(27, "Barrel"),
    BLAST_FURNACE(3, "Blast Furnace"), LECTERN(1, "Lectern"), SMOKER(3, "Smoker"), LOOM(4, "Loom"),
    CARTOGRAPHY(3, "Cartography Table"), GRINDSTONE(3, "Repair & Disenchant"), STONECUTTER(2, "Stonecutter"), CRAFTER(9, "Crafter");

    private final int size;
    private final String title;

    InventoryType(int defaultSize, String defaultTitle) {
        this.size = defaultSize;
        this.title = defaultTitle;
    }

    public int getDefaultSize() {
        return size;
    }

    public String getDefaultTitle() {
        return title;
    }

    public enum SlotType {
        RESULT, CRAFTING, ARMOR, CONTAINER, QUICKBAR, OUTSIDE, FUEL
    }
}
