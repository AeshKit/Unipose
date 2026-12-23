package aesh.kai.state.manip;

import aesh.kai.SignAccessor;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import aesh.kai.state.MultiLineTarget;
import aesh.kai.state.TextTarget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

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

        if(target instanceof EditBoxTarget(EditBox editBox)) {
            editBox.addFormatter((s, firstChar) -> {
                if(!state.isComposing()) return null;

                final int start = Math.clamp(state.startPos - firstChar, 0, s.length());
                final int end = Math.clamp(state.target.getCursorPosition() - firstChar, 0, s.length());

                final String textBefore = s.substring(0, start);
                final String hexCode = s.substring(start, end);
                final String textAfter = s.substring(end);

                final Component out = inline ?
                        Component.literal(textBefore)
                                .append(Component.literal(hexCode).withStyle(ChatFormatting.UNDERLINE))
                                .append(Component.literal(textAfter)) :
                        Component.literal(textBefore)
                                .append(Component.literal(hexCode).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY))
                                .append(Component.literal(textAfter));

                return out.getVisualOrderText();
            });
        }

        return true;
    }

    public static void stopComposing(CompositionState state) {
        if(state.target != null) state.target.deleteCharsToPos(state.startPos);
        state.reset();
    }

    public static boolean startSignComposing(CompositionState state, Screen screen) {
        final EditBox editBox = SignAccessor.getFocusedEditBox(screen);

        {
            if(!(screen instanceof AbstractSignEditScreen signEditScreen) || editBox == null) return false;
            state.sign = signEditScreen;
        }
        state.target = new EditBoxTarget(editBox);
        state.startPos = state.target.getCursorPosition();

        state.buffer = "u";

        editBox.addFormatter((s, firstChar) -> {
            if(!state.isSignComposing()) return FormattedCharSequence.forward(s, Style.EMPTY);

            final int start = Math.clamp(state.startPos - firstChar, 0, s.length());
            final int end = Math.clamp(state.target.getCursorPosition() - firstChar, 0, s.length());

            final String textBefore = s.substring(0, start);
            final String hexCode = s.substring(start, end);
            final String textAfter = s.substring(end);

            return Component.literal(textBefore)
                    .append(Component.literal(hexCode).withStyle(ChatFormatting.UNDERLINE))
                    .append(Component.literal(textAfter))
                    .getVisualOrderText();
        });

        return true;
    }

    public static void stopSignComposing(CompositionState state) {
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