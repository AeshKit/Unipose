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
        if(!(state.signHexSoFar.length() >= 2)) {
            Compose.stopSignComposing(state);
            return;
        }

        state.signHexSoFar = state.signHexSoFar.substring(0, state.signHexSoFar.length() - 1);
    }
}
