package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

import static aesh.kai.Globals.*;

public class Unipose {
    public static final String MOD_ID = "unipose";

    public static void init() {
        ClientGuiEvent.INIT_PRE.register((screen, _) -> {
            Globals.reset();

            if(screen instanceof AbstractSignEditScreen) {
                // TODO: sign stuff ~
                return null;
            }

            if(!(screen.getFocused() instanceof EditBox editBox)) return null;

            ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, s, keyEvent) -> {
                if(!isComposing) {
                    if(HexHandling.isTrigger(keyEvent) && KeyHandling.startComposing(s))
                        return EventResult.interruptTrue();
                    return EventResult.interruptFalse();
                }
                return KeyHandling.handleEditBoxKey(keyEvent, s);
            });

            ClientScreenInputEvent.CHAR_TYPED_PRE.register((_, _, characterEvent) -> {
                if(!isComposing || target == null) return EventResult.interruptFalse();

                final int c = characterEvent.codepoint();
                final boolean isHexDigit = Character.digit(c, 16) != -1;
                final int hexDigits = target.getCursorPosition() - startPos - 1;

                if(isHexDigit && hexDigits < MAX_UNICODE_HEX_DIGITS)
                    target.insertText(Character.toString(Character.toLowerCase(c)));

                return EventResult.interruptTrue();
            });

            // Last parameter "boolean" in lambda isn't in the docs, but whatever just roll with it.
            ClientScreenInputEvent.MOUSE_CLICKED_PRE.register((_, _, mouseButtonEvent, _) -> {
                if(!isComposing || target == null) return EventResult.interruptFalse();

                if(     mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_RIGHT ||
                        mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_LEFT ||
                        mouseButtonEvent.button() == InputConstants.MOUSE_BUTTON_MIDDLE
                ) {
                    reset();
                }

                return EventResult.interruptFalse();
            });

            return null;
        });
    }
}
