package aesh.kai.state.manip;

import aesh.kai.state.CompositionState;
import aesh.kai.state.TextTarget;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

public class KeyHandling {
    private static final Int2ObjectMap<String> HEX_KEYS = new Int2ObjectOpenHashMap<>(32);

    static {
        HEX_KEYS.defaultReturnValue("");

        HEX_KEYS.put(InputConstants.KEY_0, "0");
        HEX_KEYS.put(InputConstants.KEY_1, "1");
        HEX_KEYS.put(InputConstants.KEY_2, "2");
        HEX_KEYS.put(InputConstants.KEY_3, "3");
        HEX_KEYS.put(InputConstants.KEY_4, "4");
        HEX_KEYS.put(InputConstants.KEY_5, "5");
        HEX_KEYS.put(InputConstants.KEY_6, "6");
        HEX_KEYS.put(InputConstants.KEY_7, "7");
        HEX_KEYS.put(InputConstants.KEY_8, "8");
        HEX_KEYS.put(InputConstants.KEY_9, "9");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD0, "0");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD1, "1");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD2, "2");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD3, "3");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD4, "4");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD5, "5");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD6, "6");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD7, "7");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD8, "8");
        HEX_KEYS.put(InputConstants.KEY_NUMPAD9, "9");

        HEX_KEYS.put(InputConstants.KEY_A, "a");
        HEX_KEYS.put(InputConstants.KEY_B, "b");
        HEX_KEYS.put(InputConstants.KEY_C, "c");
        HEX_KEYS.put(InputConstants.KEY_D, "d");
        HEX_KEYS.put(InputConstants.KEY_E, "e");
        HEX_KEYS.put(InputConstants.KEY_F, "f");
    }


    public static EventResult handleEditBoxKey(CompositionState state, KeyEvent keyEvent, Screen s) {
        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            Composition.stopComposing(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isConfirmation()) {
            Composition.commitUnicode(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.key() == InputConstants.KEY_SPACE) {
            final TextTarget target = state.target;
            Composition.commitUnicode(state);
            if(keyEvent.hasControlDown()) target.insertText(" ");
            return EventResult.interruptFalse();
        }

        if(Composition.isTrigger(keyEvent)) {
            Composition.commitUnicode(state);
            return Composition.startComposing(state, s) ? EventResult.interruptFalse() : EventResult.pass();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            Composition.deleteChar(state);
            return EventResult.interruptFalse();
        }

        if(keyEvent.isRight()) {
            state.reset();
            return EventResult.interruptFalse();
        }

        if(keyEvent.isPaste() || isNavigationKey(keyEvent.key())) {
            Composition.commitUnicode(state);
            return EventResult.pass();
        }

        if(keyEvent.isCut()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(Composition.parse(state.hexCode()));
            Composition.stopComposing(state);
            return EventResult.interruptFalse();
        }

        if(!state.hasCtrlBeenDownTheWholeTime) {
            if(keyEvent.isCopy()) {
                Minecraft.getInstance().keyboardHandler.setClipboard(Composition.parse(state.hexCode()));
                final int highlightPos = state.startPos;
                final TextTarget target = state.target;
                Composition.commitUnicode(state);
                target.setHighlightPos(highlightPos);
                return EventResult.interruptFalse();
            }

            if(keyEvent.isSelectAll()) {
                Composition.commitUnicode(state);
                return EventResult.pass();
            }
        } else if(keyEvent.hasControlDown()) {
            final String digit = HEX_KEYS.get(keyEvent.key());
            if(!digit.isEmpty()) {
                Composition.addDigit(state, digit);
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
}