package aesh.kai;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class CompositionState {
    public EditBox target;
    public AbstractSignEditScreen sign;
    public int startPos = -1;
    public String signHexSoFar = "";

    public boolean isComposing() {
        return target != null;
    }

    public boolean isSignComposing() {
        return sign != null;
    }

    public String hexCode() {
        return target.getValue().substring(startPos + 1, target.getCursorPosition());
    }

    public void reset() {
        target = null;
        sign = null;
        startPos = -1;
        signHexSoFar = "";
    }
}