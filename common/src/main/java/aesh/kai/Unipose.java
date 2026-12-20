package aesh.kai;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

import static aesh.kai.Globals.*;

public class Unipose {
    public static final String MOD_ID = "unipose";

    public static void init() {
        ClientGuiEvent.INIT_PRE.register((screen, _) -> {
            Globals.reset();
            return EventResult.pass();
        });

        ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, s, keyEvent) -> {
            if(!isComposing) {
                // TODO: sign stuff ~
                if(!(s instanceof AbstractSignEditScreen)
                        && HexHandling.isTrigger(keyEvent)
                        && Globals.startComposing(s))
                    return EventResult.interruptTrue();
                return EventResult.pass();
            }
            return KeyHandling.handleEditBoxKey(keyEvent, s);
        });

        ClientScreenInputEvent.CHAR_TYPED_PRE.register((_, _, characterEvent) -> {
            if(!isComposing || target == null) return EventResult.pass();

            final int c = characterEvent.codepoint();
            final boolean isHexDigit = Character.digit(c, 16) != -1;
            final int hexDigits = target.getCursorPosition() - startPos - 1;

            if(isHexDigit && hexDigits < MAX_UNICODE_HEX_DIGITS)
                target.insertText(Character.toString(Character.toLowerCase(c)));

            return EventResult.interruptTrue();
        });

        // Last parameter "boolean" in lambda isn't in the docs, but whatever just roll with it.
        ClientScreenInputEvent.MOUSE_CLICKED_PRE.register((_, _, mouseButtonEvent, _) -> {
            if(isComposing && target != null) reset();
            return EventResult.pass();
        });
    }
}