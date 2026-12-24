package aesh.kai.state.manip;

import aesh.kai.Unipose;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import aesh.kai.state.MultiLineTarget;
import aesh.kai.state.TextTarget;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class Composition {
    private static final String REPLACEMENT_CHARACTER = "�"; // U+FFFD

    // Widest inputtable hex is technically u________, but only 6 digits are needed for all Unicode characters
    private static final String WIDEST_HEX = "u679420";
    private static final String WIDEST_VANILLA_GLYPH = "Æ"; // uC6. 10px width

    public static boolean startComposing(CompositionState state, Screen screen) {
        final TextTarget target;
        if(screen.getFocused() instanceof EditBox editBox && editBox.canConsumeInput())
            target = new EditBoxTarget(editBox);
        else if(screen.getFocused() instanceof MultiLineEditBox multiLine && multiLine.capturesInput())
            target = new MultiLineTarget(multiLine);
        else return false;

        final String selected = target.getSelectedText();
        target.insertText("");

        final boolean inline = target.fits(WIDEST_HEX);

        if(!inline && !target.fits(WIDEST_VANILLA_GLYPH)) {
            target.insertText(selected);
            return false;
        }

        state.target = target;
        state.startPos = target.getCursorPosition();
        state.hasCtrlBeenDownTheWholeTime = true;
        state.buffer = inline ? "" : "u";
        target.insertText("u");

        return true;
    }

    public static void stopComposing(CompositionState state) {
        if(state.target != null) state.target.deleteCharsToPos(state.startPos);
        state.reset();
    }

    public static void setPreview(CompositionState state) {
        state.target.deleteCharsToPos(state.startPos);
        state.target.insertText(Composition.parse(state.hexCode()));
    }

    public static void commitUnicode(CompositionState state) {
        final String out = parse(state.hexCode());
        state.target.setHighlightPos(state.startPos);
        state.target.insertText(out);
        state.reset();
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

    public static void deleteChar(CompositionState state) {
        if(state.isBuffered()) {
            if(state.buffer.length() < 2) {
                Composition.stopComposing(state);
                return;
            }

            state.buffer = state.buffer.substring(0, state.buffer.length() - 1);
            Composition.setPreview(state);
            return;
        }

        if(state.target.getCursorPosition() == state.startPos + 1) {
            Composition.stopComposing(state);
            return;
        }

        state.target.deleteCharsToPos(state.target.getCursorPosition() - 1);
    }

    public static void addDigit(CompositionState state, String string) {
        final int count = state.isBuffered() ?
                state.buffer.length() - 1 :
                state.target.getCursorPosition() - state.startPos - 1;
        if(count >= Unipose.MAX_UNICODE_HEX_DIGITS) return;

        if(state.isBuffered()) {
            state.buffer += string;
            setPreview(state);
        }
        else state.target.insertText(string);
    }
}
