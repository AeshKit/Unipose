package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;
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
            return EventResult.interruptFalse();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            HexHandling.commitUnicode(state);
            return EventResult.interruptFalse();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            HexHandling.commitUnicode(state);
            return Compose.startComposing(state, s) ? EventResult.interruptFalse() : EventResult.pass();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            TextManip.deleteChar(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isRight()) {
            state.reset();
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parse(state.hexCode()));
            Compose.stopComposing(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parse(state.hexCode()));
            final int highlightPos = state.startPos;
            final EditBox target = state.target;
            HexHandling.commitUnicode(state);
            target.setHighlightPos(highlightPos);
            return EventResult.interruptFalse();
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
            return EventResult.interruptFalse();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            HexHandling.commitSignUnicode(state);
            return EventResult.interruptFalse();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            HexHandling.commitSignUnicode(state);
            return Compose.startSignComposing(state, s) ? EventResult.interruptFalse() : EventResult.pass();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            TextManip.deleteCharFromSignHex(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isRight()) {
            HexHandling.commitSignHexLiteral(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parse(state.signHexCode()));
            Compose.stopSignComposing(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parse(state.signHexCode()));
            final int highlightPos = state.startPos;
            final EditBox target = state.target;
            HexHandling.commitSignUnicode(state);
            target.setHighlightPos(highlightPos);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isPaste() || keyEvent.isSelectAll() || isNavigationKey(keyEvent)) {
            HexHandling.commitSignUnicode(state);
            return EventResult.pass();
        }

        return EventResult.interruptFalse();
    }

    public static EventResult handleMultiLineEditBoxKey(CompositionState state, KeyEvent keyEvent, Screen screen) {



        return EventResult.interruptFalse();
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
