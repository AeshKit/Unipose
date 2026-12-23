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
        final String hexValue = target.getValue().substring(startPos + 1, target.getCursorPosition());
        if(hexValue.isEmpty()) return "u";
        return hexValue;
    }

    public String signHexCode() {
        if(buffer.equals("u") || buffer.isEmpty()) return "u";
        return buffer.substring(1);
    }

    public void reset() {
        target = null;
        sign = null;
        startPos = -1;
        buffer = "";
    }
}