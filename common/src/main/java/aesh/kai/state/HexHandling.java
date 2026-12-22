package aesh.kai.state;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

public class HexHandling {
    private static final String REPLACEMENT_CHARACTER = "�"; // U+FFFD

    public static void commitUnicode(CompositionState state) {
        final String out = parseForEditBox(state.hexCode());
        state.target.deleteCharsToPos(state.startPos);
        state.target.insertText(out);
        state.reset();
    }

    public static void commitSignUnicode(CompositionState state) {
        final String out = parseForSign(state.signHexCode());
        state.target.insertText(out);
        state.reset();
    }

    public static void commitSignHexLiteral(CompositionState state) {
        state.target.insertText(state.signHexSoFar);
        state.reset();
    }

    public static String parseForEditBox(String hex) {
        try {
            final int codepoint = Integer.parseInt(hex, 16);

            if(Character.isValidCodePoint(codepoint) && isValidHex(codepoint))
                return new String(Character.toChars(codepoint));
        } catch(NumberFormatException _) {}
        return REPLACEMENT_CHARACTER;
    }

    public static String parseForSign(String hex) {
        if(hex.equals("u")) return "u";
        try {
            final int codepoint = Integer.parseInt(hex, 16);

            if(Character.isValidCodePoint(codepoint))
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
