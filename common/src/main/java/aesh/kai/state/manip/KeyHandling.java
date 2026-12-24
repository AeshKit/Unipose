package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;
import aesh.kai.state.TextTarget;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class KeyHandling {
    public static EventResult handleEditBoxKey(CompositionState state, KeyEvent keyEvent, Screen s) {
        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            CompositionManip.stopComposing(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            CompositionManip.commitUnicode(state);
            return EventResult.interruptFalse();
        }

        if(CompositionManip.isTrigger(keyEvent)) {
            CompositionManip.commitUnicode(state);
            return CompositionManip.startComposing(state, s) ? EventResult.interruptFalse() : EventResult.pass();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            CompositionManip.deleteChar(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isRight()) {
            state.reset();
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(CompositionManip.parse(state.hexCode()));
            CompositionManip.stopComposing(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isCopy()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(CompositionManip.parse(state.hexCode()));
            final int highlightPos = state.startPos;
            final TextTarget target = state.target;
            CompositionManip.commitUnicode(state);
            target.setHighlightPos(highlightPos);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isPaste() || keyEvent.isSelectAll() || isNavigationKey(keyEvent)) {
            CompositionManip.commitUnicode(state);
            return EventResult.pass();
        }

        return EventResult.pass();
    }

    private static boolean isNavigationKey(KeyEvent keyEvent) {
        return switch(keyEvent.key()) {
            case InputConstants.KEY_LEFT,
                 InputConstants.KEY_UP,
                 InputConstants.KEY_DOWN,
                 InputConstants.KEY_DELETE,
                 InputConstants.KEY_TAB,
                 InputConstants.KEY_PAGEUP,
                 InputConstants.KEY_PAGEDOWN,
                 InputConstants.KEY_HOME,
                 InputConstants.KEY_END -> true;
            default -> false;
        };
    }
}