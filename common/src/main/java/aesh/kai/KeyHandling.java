package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class KeyHandling {
    public static EventResult handleEditBoxKey(CompositionState state, KeyEvent keyEvent, Screen s) {
        if(state.target == null) return EventResult.pass();

        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            Compose.stopComposing(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            HexHandling.commitHexValue(state);
            return EventResult.interruptTrue();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            HexHandling.commitHexValue(state);
            return Compose.startComposing(state, s) ? EventResult.interruptTrue() : EventResult.interruptFalse();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            TextManip.deleteChar(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isRight()) {
            state.reset();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCut()) {
            String hex = state.target.getValue().substring(state.startPos + 1, state.target.getCursorPosition());
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(hex));
            // Not a sign, but parseForSign is more inclusive to illegal values.
            // These values can still be pasted in a sign, or in some cases used by the OS
            Compose.stopComposing(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCopy()) {
            String hex = state.target.getValue().substring(state.startPos + 1, state.target.getCursorPosition());
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(hex));
            return EventResult.interruptTrue();
        }

        if(keyEvent.isPaste()) {
            HexHandling.commitHexValue(state);
            return EventResult.pass();
        }

        if(keyEvent.isSelectAll() || isNavigationKey(keyEvent)) {
            state.reset();
            return EventResult.pass();
        }

        return EventResult.pass();
    }

    public static EventResult handleSignKey(CompositionState state, KeyEvent keyEvent, Screen s) {
        if(state.target == null) return EventResult.pass();

        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            Compose.stopSignComposing(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            HexHandling.commitHexValue(state);
            return EventResult.interruptTrue();
        }

        return EventResult.pass();
    }

    private static boolean isNavigationKey(KeyEvent keyEvent) {
        return switch(keyEvent.key()) {
            case InputConstants.KEY_LEFT,
                 InputConstants.KEY_UP,
                 InputConstants.KEY_DOWN,
                 InputConstants.KEY_DELETE,
                 InputConstants.KEY_HOME,
                 InputConstants.KEY_END -> true;
            default -> false;
        };
    }
}
