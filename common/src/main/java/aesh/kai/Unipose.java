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
import net.minecraft.client.gui.screens.inventory.BookEditScreen;

public class Unipose {
    public static final String MOD_ID = "unipose";

    // 8 for parity, even though 0x10FFFF is the biggest value
    private static final int MAX_UNICODE_HEX_DIGITS = 8;

    public static void init() {
        final CompositionState state = new CompositionState();

        TextOverlay.register(state);

        ClientGuiEvent.INIT_PRE.register((_, _) -> {
            state.reset();
            return EventResult.pass();
        });

        ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, screen, keyEvent) -> {
            if(state.isComposing()) return KeyHandling.handleEditBoxKey(state, keyEvent, screen);
            if(state.isSignComposing()) return KeyHandling.handleSignKey(state, keyEvent, screen);
            if(state.isMultiLineComposing()) return KeyHandling.handleMultiLineEditBoxKey(state, keyEvent, screen);
            if(!HexHandling.isTrigger(keyEvent) || !(screen.getFocused() instanceof EditBox || screen.getFocused() instanceof MultiLineEditBox)) return EventResult.pass();

            boolean started;
            if(screen instanceof AbstractSignEditScreen) started = Compose.startSignComposing(state, screen);
            else if(screen instanceof BookEditScreen) started = Compose.startMultiLineComposing(state, screen);
            else started = Compose.startComposing(state, screen);

            return started ? EventResult.interruptFalse() : EventResult.pass();
        });

        ClientScreenInputEvent.CHAR_TYPED_PRE.register((_, _, characterEvent) -> {
            if(!(state.isComposing() || state.isSignComposing()) || state.target == null) return EventResult.pass();

            final int c = characterEvent.codepoint();
            final boolean isHexDigit = Character.digit(c, 16) != -1;
            final int hexDigits = state.target.getCursorPosition() - state.startPos - 1;

            if(!isHexDigit || hexDigits >= MAX_UNICODE_HEX_DIGITS) return EventResult.interruptFalse();

            if(state.isComposing()) {
                state.target.insertText(Character.toString(Character.toLowerCase(c)));
            } else if(state.signHexSoFar.length() < MAX_UNICODE_HEX_DIGITS + 1) { // state.isSignComposing == true
                state.signHexSoFar += Character.toString(Character.toLowerCase(c));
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