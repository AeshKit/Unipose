package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;

public class TextManip {
    public static void deleteChar(CompositionState state) {
        if(state.target.getCursorPosition() == state.startPos + 1) {
            Compose.stopComposing(state);
            return;
        }

        state.target.deleteCharsToPos(state.target.getCursorPosition() - 1);
    }

    public static void deleteCharFromSignHex(CompositionState state) {
        if(!(state.buffer.length() >= 2)) {
            Compose.stopSignComposing(state);
            return;
        }

        state.buffer = state.buffer.substring(0, state.buffer.length() - 1);
    }
}
