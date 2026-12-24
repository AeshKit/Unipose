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

        if(keyEvent.isPaste() || keyEvent.isSelectAll() || isNavigationKey(keyEvent.key())) {
            CompositionManip.commitUnicode(state);
            return EventResult.pass();
        }

        if(keyEvent.hasControlDown()) {
            final String string = getHexKey(keyEvent.key());
            if(!string.isEmpty()) {
                CompositionManip.addStringUnsafe(state, string);
                return EventResult.interruptFalse();
            }
        }

        return EventResult.pass();
    }

    private static boolean isNavigationKey(int keyEvent) {
        return switch(keyEvent) {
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

    private static String getHexKey(int keyEvent) {
        return switch(keyEvent) {
            case InputConstants.KEY_1 -> "1";
            case InputConstants.KEY_2 -> "2";
            case InputConstants.KEY_3 -> "3";
            case InputConstants.KEY_4 -> "4";
            case InputConstants.KEY_5 -> "5";
            case InputConstants.KEY_6 -> "6";
            case InputConstants.KEY_7 -> "7";
            case InputConstants.KEY_8 -> "8";
            case InputConstants.KEY_9 -> "9";
            case InputConstants.KEY_0 -> "0";
            case InputConstants.KEY_A -> "a";
            case InputConstants.KEY_B -> "b";
            case InputConstants.KEY_C -> "c";
            case InputConstants.KEY_D -> "d";
            case InputConstants.KEY_E -> "e";
            case InputConstants.KEY_F -> "f";
            default -> "";
        };
    }
}