package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

import static aesh.kai.Globals.reset;
import static aesh.kai.Globals.startPos;
import static aesh.kai.Globals.target;

public class HexHandling {
    public static void commitHexValue() {
        if(target == null) {
            reset();
            return;
        }

        final String out = parseForEditBox(
                target.getValue().substring(
                        startPos + 1,
                        target.getCursorPosition()
                )
        );
        target.deleteCharsToPos(startPos);
        target.insertText(out);
        reset();
    }

    public static String parseForEditBox(String hex) {
        try {
            final int codepoint = Integer.parseInt(hex, 16);

            if(Character.isValidCodePoint(codepoint) && isValidHex(codepoint))
                return new String(Character.toChars(codepoint));
        } catch(NumberFormatException _) {}
        return "�"; // U+FFFD, or REPLACEMENT CHARACTER
    }

    public static String parseForSign(String hex) {
        try {
            final int codepoint = Integer.parseInt(hex, 16);

            if(Character.isValidCodePoint(codepoint))
                return new String(Character.toChars(codepoint));
        } catch(NumberFormatException _) {}
        return "�"; // U+FFFD, or REPLACEMENT CHARACTER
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
