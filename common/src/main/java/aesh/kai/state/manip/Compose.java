package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import aesh.kai.state.MultiLineTarget;
import aesh.kai.state.TextTarget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class Compose {
    // Widest inputtable hex is technically u________, but only 6 digits are needed for all Unicode characters
    private static final String WIDEST_HEX = "u679420";
    private static final String WIDEST_VANILLA_GLYPH = "Æ"; // uC6. 10px width

    public static boolean startComposing(CompositionState state, Screen screen) {
        final TextTarget target;
        if(screen.getFocused() instanceof EditBox editBox)
            target = new EditBoxTarget(editBox);
        else if(screen.getFocused() instanceof MultiLineEditBox multiLine)
            target = new MultiLineTarget(multiLine);
        else return false;

        if(screen instanceof AbstractSignEditScreen) state.isSignComposing = true;

        final String selected = target.getSelectedText();
        target.insertText("");

        final boolean inline = fits(target, WIDEST_HEX);

        if(!inline && !fits(target, WIDEST_VANILLA_GLYPH)) {
            target.insertText(selected);
            return false;
        }

        state.target = target;
        state.startPos = target.getCursorPosition();
        state.buffer = inline ? "" : "u";
        target.insertText("u");

        return true;
    }

    public static void stopComposing(CompositionState state) {
        if(state.target != null) state.target.deleteCharsToPos(state.startPos);
        state.reset();
    }

    static boolean fits(TextTarget target, String text) {
        final int start = target.getCursorPosition();
        target.insertText(text);
        final boolean fits = target.getCursorPosition() == start + text.length();
        target.deleteCharsToPos(start);
        return fits;
    }

    public static void setPreview(CompositionState state) {
        state.target.deleteCharsToPos(state.startPos);
        state.target.insertText(HexHandling.parse(state.hexCode()));
    }
}