package org.bukkit.craftbukkit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.craftbukkit.block.sign.CraftSignSide;

public class CraftSign<T extends SignBlockEntity> extends CraftBlockEntityState<T> implements Sign {
    // Names of these members are used by BKCommonLib
    private final CraftSignSide front;
    private final CraftSignSide back;

    public CraftSign(Block block, T blockEntity) {
        super(block, blockEntity);
        this.front = new CraftSignSide(blockEntity.getText(SignTextSlot.FRONT));
        this.back = new CraftSignSide(blockEntity.getText(SignTextSlot.BACK));
    }

    @Override
    public String[] getLines() {
        return front.getLines();
    }

    @Override
    public String getLine(int index) {
        return front.getLine(index);
    }

    @Override
    public void setLine(int index, String line) {
        front.setLine(index, line);
    }

    @Override
    public SignSide getSide(Side side) {
        return side == Side.FRONT ? front : back;
    }

    @Override
    protected void applyTo(T blockEntity) {
        blockEntity.setText(front.applyTo(blockEntity.getText(SignTextSlot.FRONT)), SignTextSlot.FRONT);
        blockEntity.setText(back.applyTo(blockEntity.getText(SignTextSlot.BACK)), SignTextSlot.BACK);
    }
}
