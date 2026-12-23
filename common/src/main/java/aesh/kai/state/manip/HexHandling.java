package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

public class HexHandling {
    private static final String REPLACEMENT_CHARACTER = "�"; // U+FFFD

    public static void commitUnicode(CompositionState state) {
        final String out = parse(state.hexCode());
        state.target.deleteCharsToPos(state.startPos);
        state.target.insertText(out);
        state.reset();
    }

    public static void commitHexLiteral(CompositionState state) {
        if(!state.buffer.isEmpty()) {
            state.target.deleteCharsToPos(state.startPos);
            insertText(state);
        }
        state.reset();
    }

    // add each character iteratively. MultiLineEditBox rejects whole string if it is too long.
    private static void insertText(CompositionState state) {
        for(int i = 0; i < state.buffer.length(); i++) {
            final int before = state.target.getCursorPosition();
            state.target.insertText(state.buffer.substring(i, i + 1));
            if(state.target.getCursorPosition() == before) break;
        }
    }

    public static String parse(String hex) {
        if(hex.equals("u")) return "u";
        try {
            final int codepoint = Integer.parseInt(hex, 16);

            if(Character.isValidCodePoint(codepoint) && isValidHex(codepoint))
                return new String(Character.toChars(codepoint));
        } catch(NumberFormatException _) {}
        return REPLACEMENT_CHARACTER;
    }

    public static boolean isValidHex(int c) {
        return c > 0x1F && c != 0x7F && c != 0xA7;
    }

    public static boolean isTrigger(KeyEvent keyEvent) {
        return keyEvent.key() == InputConstants.KEY_U
                && keyEvent.hasControlDown()
                && keyEvent.hasShiftDown();
    }
}
