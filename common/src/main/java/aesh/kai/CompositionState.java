package aesh.kai;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class CompositionState {
    public EditBox target;
    public AbstractSignEditScreen sign;
    private int startPos = -1;

    public boolean isComposing() {
        return target != null;
    }

    public int getStartPos() {
        return startPos;
    }

    public void setStartPos(int startingPosition) {
        startPos = startingPosition;
    }

    public String hexCode() {
        return target.getValue().substring(startPos + 1, target.getCursorPosition());
    }

    public void reset() {
        target = null;
        sign = null;
        startPos = -1;
    }
}