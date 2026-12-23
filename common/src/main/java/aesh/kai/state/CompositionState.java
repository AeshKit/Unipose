package aesh.kai.state;

import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class CompositionState {
    public TextTarget target = null;
    public AbstractSignEditScreen sign = null;
    public int startPos = -1;
    public String buffer = "";

    public boolean isComposing() {
        return target != null && !isSignComposing();
    }

    public boolean isSignComposing() {
        return sign != null;
    }

    public String hexCode() {
        final String hex = isBuffered() ?
                buffer.substring(1) :
                target.getValue().substring(startPos + 1, target.getCursorPosition());
        return hex.isEmpty() ? "u" : hex;
    }

    public boolean isBuffered() {
        return !buffer.isEmpty();
    }

    public void reset() {
        target = null;
        sign = null;
        startPos = -1;
        buffer = "";
    }
}