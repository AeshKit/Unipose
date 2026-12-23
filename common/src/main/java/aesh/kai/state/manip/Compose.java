package aesh.kai.state.manip;

import aesh.kai.SignAccessor;
import aesh.kai.state.CompositionState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class Compose {
    public static boolean startComposing(CompositionState state, Screen screen) {
        final TextTarget target;
        if(screen.getFocused() instanceof EditBox editBox) target = new EditBoxTarget(editBox);
        else if(screen.getFocused() instanceof MultiLineEditBox multiLine) target = new MultiLineTarget(multiLine);
        else return false;

        target.insertText("u");

        state.target = target;
        state.startPos = target.getCursorPosition() - 1;

        if(target instanceof EditBoxTarget(EditBox box)) {
            box.addFormatter((s, firstChar) -> {
                if(!state.isComposing()) return FormattedCharSequence.forward(s, Style.EMPTY);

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
        state.target = editBox;
        state.startPos = state.target.getCursorPosition();

        state.signHexSoFar = "u";

        state.target.addFormatter((s, firstChar) -> {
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

    public static boolean startMultiLineComposing(CompositionState state, Screen screen) {
        {
            if(!(screen.getFocused() instanceof MultiLineEditBox multiLineEditBox)) return false;
            state.multiLineTarget = multiLineEditBox;
        }
        state.startPos = state.multiLineTarget.getX();
        state.startPosY = state.multiLineTarget.getY();
        state.multiLineTarget.setValue(state.multiLineTarget.getValue() + "u");

//        state.multiLineTarget.?????((s, firstChar) -> {
//            if(!state.isMultiLineComposing()) return FormattedCharSequence.forward(s, Style.EMPTY);
//
//            final int start = Math.clamp(state.startPos - firstChar, 0, s.length());
//            final int end = Math.clamp(state.target.getCursorPosition() - firstChar, 0, s.length());
//
//            final String textBefore = s.substring(0, start);
//            final String hexCode = s.substring(start, end);
//            final String textAfter = s.substring(end);
//
//            return Component.literal(textBefore)
//                    .append(Component.literal(hexCode).withStyle(ChatFormatting.UNDERLINE))
//                    .append(Component.literal(textAfter))
//                    .getVisualOrderText();
//        });

        return true;
    }
}
