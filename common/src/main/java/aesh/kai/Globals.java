package aesh.kai;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class Globals {
    // 8 for parity, even though 0x10FFFF is the biggest value
    public static final int MAX_UNICODE_HEX_DIGITS = 8;

    public static boolean isComposing = false;
    public static boolean isSignComposing = false;
    public static EditBox target = null;
    public static AbstractSignEditScreen sign = null;
    public static int startPos = -1;

    public static boolean startComposing(Screen screen) {
        if(!(screen.getFocused() instanceof EditBox editBox)) return false;

        target = editBox;
        isComposing = true;
        editBox.insertText("u");
        startPos = editBox.getCursorPosition() - 1;

        editBox.addFormatter((s, firstChar) -> {
            if(!isComposing) return FormattedCharSequence.forward(s, Style.EMPTY);

            final int start = Math.clamp(startPos - firstChar, 0, s.length());
            final int end = Math.clamp(target.getCursorPosition() - firstChar, 0, s.length());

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

    public static boolean startSignComposing(Screen screen) {
        if(!(screen instanceof AbstractSignEditScreen signEditScreen) || !signEditScreen.isFocused()) return false;

        sign = signEditScreen;
        isSignComposing = true;

        return true;
    }

    public static void stopComposing() {
        if(target != null) target.deleteCharsToPos(startPos);
        reset();
    }

    public static void reset() {
        isComposing = false;
        target = null;
        startPos = -1;
    }
}
