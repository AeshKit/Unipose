package aesh.kai;

import aesh.kai.render.TextOverlay;
import aesh.kai.state.manip.Compose;
import aesh.kai.state.CompositionState;
import aesh.kai.state.manip.HexHandling;
import aesh.kai.state.manip.KeyHandling;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class Unipose {
    public static final String MOD_ID = "unipose";
    public static CompositionState state = new CompositionState();

    // 8 for parity, even though 0x10FFFF is the biggest value
    private static final int MAX_UNICODE_HEX_DIGITS = 8;

    public static void init() {

        TextOverlay.register(state);

        ClientGuiEvent.INIT_PRE.register((_, _) -> {
            state.reset();
            return EventResult.pass();
        });

        ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, screen, keyEvent) -> {
            if(state.isComposing()) return KeyHandling.handleEditBoxKey(state, keyEvent, screen);
            if(state.isSignComposing()) return KeyHandling.handleSignKey(state, keyEvent, screen);
            if(!HexHandling.isTrigger(keyEvent) || !(screen.getFocused() instanceof EditBox || screen.getFocused() instanceof MultiLineEditBox)) return EventResult.pass();

            final boolean started = (screen instanceof AbstractSignEditScreen) ?
                    Compose.startSignComposing(state, screen) :
                    Compose.startComposing(state, screen);

            return started ? EventResult.interruptFalse() : EventResult.pass();
        });

        ClientScreenInputEvent.CHAR_TYPED_PRE.register((_, _, characterEvent) -> {
            if(!(state.isComposing() || state.isSignComposing()) || state.target == null) return EventResult.pass();

            final int c = characterEvent.codepoint();
            final boolean isHexDigit = Character.digit(c, 16) != -1;
            final int hexDigits = state.buffer.isEmpty() ?
                    state.target.getCursorPosition() - state.startPos - 1 :
                    state.buffer.length() - 1;

            if(!isHexDigit || hexDigits >= MAX_UNICODE_HEX_DIGITS) return EventResult.interruptFalse();

            final String digit = Character.toString(Character.toLowerCase(c));
            if(state.buffer.isEmpty()) {
                state.target.insertText(digit);
            } else {
                state.buffer += digit;
                if(state.isBuffered()) Compose.setPreview(state);
            }

            return EventResult.interruptFalse();
        });

        // Last parameter "boolean" in lambda isn't in the docs, but whatever just roll with it.
        ClientScreenInputEvent.MOUSE_CLICKED_PRE.register((_, _, _, _) -> {
            if(state.isComposing() && state.target != null) state.reset();
            else if(state.isSignComposing() && state.target != null) HexHandling.commitSignHexLiteral(state);

            return EventResult.pass();
        });
    }
}