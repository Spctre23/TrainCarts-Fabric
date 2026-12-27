package org.bukkit.craftbukkit.block.sign;

import net.minecraft.world.level.block.entity.SignText;
import org.bukkit.block.sign.SignSide;
import org.bukkit.craftbukkit.util.CraftChatMessage;

public class CraftSignSide implements SignSide {
    private final SignText text;
    private String[] originalLines = null;
    private String[] lines = null;

    public CraftSignSide(SignText text) {
        this.text = text;
    }

    @Override
    public String[] getLines() {
        if (lines == null) {
            lines = new String[SignText.LINES];
            for (int i = 0; i < lines.length; i++) {
                lines[i] = CraftChatMessage.fromComponent(text.getMessages(false).get(i));
            }
            originalLines = lines.clone();
        }
        return lines;
    }

    @Override
    public String getLine(int index) {
        return getLines()[index];
    }

    @Override
    public void setLine(int index, String line) {
        getLines()[index] = line == null ? "" : line;
    }

    /** Applies the lines that were changed. Other lines are left alone, so that their formatting isn't lost. */
    public SignText applyTo(SignText current) {
        if (lines == null) {
            return current;
        }
        SignText.Mutable mutable = null;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i] == null ? "" : lines[i];
            if (!line.equals(originalLines[i])) {
                if (mutable == null) {
                    mutable = current.asMutable();
                }
                mutable.setLine(i, CraftChatMessage.fromStringOrEmpty(line));
            }
        }
        return mutable == null ? current : mutable.asImmutable();
    }
}
