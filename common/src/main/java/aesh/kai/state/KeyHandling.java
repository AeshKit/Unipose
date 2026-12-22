package aesh.kai.state;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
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
            HexHandling.commitUnicode(state);
            return EventResult.interruptTrue();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            HexHandling.commitUnicode(state);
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
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(state.hexCode()));
            // Not a sign, but parseForSign is more inclusive to illegal values.
            // These values can still be pasted in a sign, or in some cases used by the OS
            Compose.stopComposing(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(state.hexCode()));
            final int highlightPos = state.startPos;
            final EditBox target = state.target;
            HexHandling.commitUnicode(state);
            target.setHighlightPos(highlightPos);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isPaste() || keyEvent.isSelectAll() || isNavigationKey(keyEvent)) {
            HexHandling.commitUnicode(state);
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
            HexHandling.commitSignUnicode(state);
            return EventResult.interruptTrue();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            HexHandling.commitSignUnicode(state);
            return Compose.startSignComposing(state, s) ? EventResult.interruptTrue() : EventResult.interruptFalse();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            TextManip.deleteCharFromSignHex(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isRight()) {
            HexHandling.commitSignHexLiteral(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(state.signHexCode()));
            Compose.stopSignComposing(state);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(state.signHexCode()));
            final int highlightPos = state.startPos;
            final EditBox target = state.target;
            HexHandling.commitSignUnicode(state);
            target.setHighlightPos(highlightPos);
            return EventResult.interruptTrue();
        }

        if(keyEvent.isPaste() || keyEvent.isSelectAll() || isNavigationKey(keyEvent)) {
            HexHandling.commitSignUnicode(state);
            return EventResult.pass();
        }

        return EventResult.interruptTrue();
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
