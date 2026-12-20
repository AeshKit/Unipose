package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class Unipose {
    public static final String MOD_ID = "unipose";

    // 8 for parity, even though 0x10FFFF is the biggest value
    public static final int MAX_UNICODE_HEX_DIGITS = 8;

    private static boolean isComposing = false;
    private static EditBox target = null;
    private static int startPos = -1;

    public static void init() {
        ClientGuiEvent.INIT_PRE.register((scrn, _) -> {
            reset();

            if(scrn instanceof AbstractSignEditScreen) {
                // TODO: sign stuff ~
                return null;
            }

            if(!(scrn.getFocused() instanceof EditBox editBox)) return null;

            ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, screen, keyEvent) -> {
                if(!isComposing) {
                    if(isTrigger(keyEvent) && startComposing(screen)) return EventResult.interruptTrue();
                    return EventResult.interruptFalse();
                }
                return handleEditBoxKey();
            });

            return null;
        });
    }

    private static EventResult handleEditBoxKey() {

        return EventResult.interruptFalse();
    }

    private static boolean startComposing(Screen screen) {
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

    private static boolean isTrigger(KeyEvent keyEvent) {
        return keyEvent.key() == InputConstants.KEY_U
                && keyEvent.hasControlDown()
                && keyEvent.hasShiftDown();
    }

    private static void reset() {
        isComposing = false;
        target = null;
        startPos = -1;
    }
}
