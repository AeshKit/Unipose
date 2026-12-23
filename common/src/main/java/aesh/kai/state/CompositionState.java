package aesh.kai.state;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;

public class CompositionState {
    public EditBox target = null;
    public AbstractSignEditScreen sign = null;
    public BookEditScreen book = null;
    public int startPos = -1;
    public String signHexSoFar = "";

    public boolean isComposing() {
        return target != null && !isSignComposing() && !isBookComposing();
    }

    public boolean isSignComposing() {
        return sign != null;
    }
    public boolean isBookComposing() { return book != null; }

    public String hexCode() {
        final String hexValue = target.getValue().substring(startPos + 1, target.getCursorPosition());
        if(hexValue.isEmpty()) return "u";
        return hexValue;
    }

    public String signHexCode() {
        if(signHexSoFar.equals("u") || signHexSoFar.isEmpty()) return "u";
        return signHexSoFar.substring(1);
    }

    public void reset() {
        target = null;
        sign = null;
        book = null;
        startPos = -1;
        signHexSoFar = "";
    }
}