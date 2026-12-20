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

    public static boolean isComposing = false;
    public static EditBox target = null;
    public static int startPos = -1;

    public static void init() {
        ClientGuiEvent.INIT_PRE.register((screen, _) -> {
            reset();

            if(screen instanceof AbstractSignEditScreen) {
                // TODO: sign stuff ~
                return null;
            }

            if(!(screen.getFocused() instanceof EditBox editBox)) return null;

            ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, s, keyEvent) -> {
                if(!isComposing) {
                    if(isTrigger(keyEvent) && startComposing(s)) return EventResult.interruptTrue();
                    return EventResult.interruptFalse();
                }
                return KeyHandling.handleEditBoxKey(keyEvent, s);
            });

            return null;
        });
    }

    private static boolean isTrigger(KeyEvent keyEvent) {
        return keyEvent.key() == InputConstants.KEY_U
                && keyEvent.hasControlDown()
                && keyEvent.hasShiftDown();
    }
}
