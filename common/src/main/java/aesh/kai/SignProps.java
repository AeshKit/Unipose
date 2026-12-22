package aesh.kai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;

public class SignProps {
    public static boolean canCharacterFit(CompositionState state, Screen screen, int codePoint) {
        final String value = state.target.getValue();
        final int end = state.target.getCursorPosition();
        if(state.startPos < 0 || state.startPos > end || !Character.isValidCodePoint(codePoint)) return false;

        final String result = value.substring(0, state.startPos)
                + Character.toString(codePoint)
                + value.substring(end);

        // hanging signs are smol
        final int maxWidth = screen instanceof HangingSignEditScreen ? 60 : 90;
        return Minecraft.getInstance().font.width(result) <= maxWidth;
    }

    public static boolean canCharacterFit(CompositionState state, Screen screen, String input) {
        final String value = state.target.getValue();
        final int end = state.target.getCursorPosition();
        if(state.startPos < 0 || state.startPos > end || input.isEmpty()) return false;

        final String result = value.substring(0, state.startPos)
                + input
                + value.substring(end);

        final int maxWidth = screen instanceof HangingSignEditScreen ? 60 : 90;
        return Minecraft.getInstance().font.width(result) <= maxWidth;
    }
}
