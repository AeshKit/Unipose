package aesh.kai;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.EventResult;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import static aesh.kai.Globals.startPos;
import static aesh.kai.Globals.target;
import static aesh.kai.Globals.isComposing;

public class KeyHandling {
    public static EventResult handleEditBoxKey(KeyEvent keyEvent, Screen s) {
        if(keyEvent.isEscape() || (keyEvent.hasControlDown() && keyEvent.key() == InputConstants.KEY_BACKSPACE)) {
            Globals.stopComposing();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isConfirmation() || keyEvent.key() == InputConstants.KEY_SPACE) {
            if(target != null) HexHandling.commitHexValue();
            return EventResult.interruptTrue();
        }

        if(HexHandling.isTrigger(keyEvent)) {
            if(target != null) HexHandling.commitHexValue();
            return startComposing(s) ? EventResult.interruptTrue() : EventResult.interruptFalse();
        }

        if(keyEvent.key() == InputConstants.KEY_BACKSPACE) {
            if(target != null) TextManip.deleteChar();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isRight()) {
            Globals.reset();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCut()) {
            if(target != null) {
                String hex = target.getValue().substring(startPos + 1, target.getCursorPosition());
                Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(hex));
                // Not a sign, but parseForSign is more inclusive to illegal values.
                // These values can still be pasted in a sign, or in some cases used by the OS
            }
            Globals.stopComposing();
            return EventResult.interruptTrue();
        }

        if(keyEvent.isCopy()) {
            if(target != null) {
                String hex = target.getValue().substring(startPos + 1, target.getCursorPosition());
                Minecraft.getInstance().keyboardHandler.setClipboard(HexHandling.parseForSign(hex));
            }
            return EventResult.interruptTrue();
        }

        if(keyEvent.isPaste()) {
            if(target != null) HexHandling.commitHexValue();
            return EventResult.interruptFalse();
        }

        if(keyEvent.isSelectAll()) {
            Globals.reset();
            return EventResult.interruptFalse();
        }

        return EventResult.interruptFalse();
    }

    public static boolean startComposing(Screen screen) {
        if(!(screen.getFocused() instanceof EditBox editBox)) return false;

        target = editBox;
        isComposing = true;
        editBox.insertText("u");
        startPos = editBox.getCursorPosition() - 1;

        editBox.addFormatter((s, firstChar) -> {
            if(!isComposing) return FormattedCharSequence.forward(s, Style.EMPTY);

            final int start = Math.clamp(startPos - firstChar, 0, s.length());
            final int end = Math.clamp(target.getCursorPosition() - firstChar, 0, s.length());

            final String textBefore = s.substring(0, start);
            final String hexCode = s.substring(start, end);
            final String textAfter = s.substring(end);

            return Component.literal(textBefore)
                    .append(Component.literal(hexCode).withStyle(ChatFormatting.UNDERLINE))
                    .append(Component.literal(textAfter))
                    .getVisualOrderText();
        });

        return true;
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
