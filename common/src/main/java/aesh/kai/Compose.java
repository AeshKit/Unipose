package aesh.kai;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class Compose {
    public static boolean startComposing(CompositionState compositionState, Screen screen) {
        if(!(screen.getFocused() instanceof EditBox editBox)) return false;

        compositionState.target = editBox;
        editBox.insertText("u");
        compositionState.startPos = editBox.getCursorPosition() - 1;

        editBox.addFormatter((s, firstChar) -> {
            if(!compositionState.isComposing()) return FormattedCharSequence.forward(s, Style.EMPTY);

            final int start = Math.clamp(compositionState.startPos - firstChar, 0, s.length());
            final int end = Math.clamp(compositionState.target.getCursorPosition() - firstChar, 0, s.length());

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

    public static void stopComposing(CompositionState compositionState) {
        if(compositionState.target != null) compositionState.target.deleteCharsToPos(compositionState.startPos);
        compositionState.reset();
    }

    public static boolean startSignComposing(CompositionState compositionState, Screen screen) {
        if(!(screen instanceof AbstractSignEditScreen signEditScreen) || !signEditScreen.isFocused()) return false;
        compositionState.sign = signEditScreen;

        // TODO: more sign stuffs ~
        return true;
    }
}
