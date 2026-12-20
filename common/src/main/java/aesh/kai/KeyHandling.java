package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import static aesh.kai.Unipose.startPos;
import static aesh.kai.Unipose.target;
import static aesh.kai.Unipose.isComposing;

public class KeyHandling {
    public static EventResult handleEditBoxKey(KeyEvent keyEvent, Screen s) {
        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            GlobalsHandling.stopComposing();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            if(target != null) HexHandling.commitHexValue();
            return EventResult.interruptTrue();
        }

        return EventResult.interruptFalse();
    }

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
}
