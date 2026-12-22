package aesh.kai;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class Unipose {
    public static final String MOD_ID = "unipose";

    // 8 for parity, even though 0x10FFFF is the biggest value
    private static final int MAX_UNICODE_HEX_DIGITS = 8;

    public static void init() {
        final CompositionState state = new CompositionState();

        ClientGuiEvent.INIT_PRE.register((_, _) -> {
            state.reset();
            return EventResult.pass();
        });

        ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, s, keyEvent) -> {
            if(state.isComposing()) return KeyHandling.handleEditBoxKey(state, keyEvent, s);
            if(!HexHandling.isTrigger(keyEvent)) return EventResult.pass();

            final boolean started = (s instanceof AbstractSignEditScreen) ?
                    Compose.startSignComposing(state, s) :
                    Compose.startComposing(state, s);

            return started ? EventResult.interruptTrue() : EventResult.pass();
        });

        ClientScreenInputEvent.CHAR_TYPED_PRE.register((_, _, characterEvent) -> {
            if(!state.isComposing() || state.target == null) return EventResult.pass();

            final int c = characterEvent.codepoint();
            final boolean isHexDigit = Character.digit(c, 16) != -1;
            final int hexDigits = state.target.getCursorPosition() - state.startPos - 1;

            if(isHexDigit && hexDigits < MAX_UNICODE_HEX_DIGITS)
                state.target.insertText(Character.toString(Character.toLowerCase(c)));

            return EventResult.interruptTrue();
        });

        // Last parameter "boolean" in lambda isn't in the docs, but whatever just roll with it.
        ClientScreenInputEvent.MOUSE_CLICKED_PRE.register((_, _, _, _) -> {
            if(state.isComposing() && state.target != null) state.reset();
            return EventResult.pass();
        });
    }
}