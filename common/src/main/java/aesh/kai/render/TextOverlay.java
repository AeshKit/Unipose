package aesh.kai.render;

import aesh.kai.mixin.EditBoxAccessor;
import aesh.kai.mixin.MultiLineEditBoxAccessor;
import aesh.kai.mixin.MultiLineTextFieldAccessor;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import aesh.kai.state.MultiLineTarget;
import aesh.kai.state.manip.HexHandling;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public class TextOverlay {
    private static final int SIGN_TITLE_Y = 10;
    private static final int PADDING = 4;

    public static void register(final CompositionState state) {
        ClientGuiEvent.INIT_POST.register((_, screenAccess) -> screenAccess.addRenderableOnly(getSignRenderable(state)));

        ClientGuiEvent.INIT_POST.register((_, screenAccess) -> screenAccess.addRenderableOnly(getEditBoxRenderable(state)));
    }

    private static Renderable getEditBoxRenderable(final CompositionState state) {
        return graphics -> {
            if(!state.isComposing()) return;
            final Font font = Minecraft.getInstance().font;

            final int posX;
            final int posY;
            if(state.target instanceof EditBoxTarget(EditBox editBox)) {
                final EditBoxAccessor accessor = (EditBoxAccessor) editBox;
                final int displayPos = Math.min(accessor.getDisplayPos(), state.startPos);
                posX = accessor.getTextX() + font.width(editBox.getValue().substring(displayPos, state.startPos));
                posY = editBox.getY();
            } else if(state.target instanceof MultiLineTarget(MultiLineEditBox editBox)) {
                final MultilineTextField field = ((MultiLineEditBoxAccessor) editBox).getTextField();
                final String value = field.value();

                // finds the line holding startPos
                // There's probably a better way of doing this . .
                final int[] count = {0};
                final int[] found = {0, 0}; // index, start
                font.getSplitter().splitLines(
                        value,
                        ((MultiLineTextFieldAccessor) ((MultiLineEditBoxAccessor) editBox).getTextField()).getWidth(),
                        Style.EMPTY,
                        false, (_, begin, _) -> {
                    if(begin <= state.startPos) {
                        found[0] = count[0];
                        found[1] = begin;
                    }
                    count[0]++;
                });

                posX = editBox.getX() + PADDING + font.width(value.substring(found[1], state.startPos));
                posY = editBox.getY() + PADDING + found[0] * font.lineHeight - (int) editBox.scrollAmount();
            } else return;

            final Component text = state.isBuffered() ?
                    Component.literal(state.buffer).withStyle(ChatFormatting.UNDERLINE) :
                    Component.literal(HexHandling.parse(state.hexCode())).withStyle(ChatFormatting.ITALIC);

            final int textColor = 0xFF_AAAAAA;
            final int backgroundColor = 0xBB_000000;

            final int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            // clamp to screen width such that the preview can't run off the right side of the screen.
            final int x = Math.clamp(posX, 2, Math.max(2, screenWidth - font.width(text) - 2));
            // show preview below edit box if it would be cut-off by the top of the screen
            final int y = posY - font.lineHeight - 6 < 0 ?
                    posY + 2 * font.lineHeight + 4 :
                    posY - font.lineHeight - 4;

            graphics.fill(x - 2, y - 2, x + font.width(text) + 2, y + font.lineHeight + 2, backgroundColor);
            graphics.text(font, text, x, y, textColor);
        };
    }

    private static Renderable getSignRenderable(final CompositionState state) {
        return graphics -> {
            if(!state.isSignComposing()) return;
            final Font font = Minecraft.getInstance().font;
            final int x = state.sign.width / 2 - font.width(state.sign.getTitle()) / 2;
            final int descent = font.lineHeight + 4;
            final int y = SIGN_TITLE_Y + descent;

            final Component unicodeHex = Component.literal(state.buffer).withStyle(ChatFormatting.UNDERLINE);
            final Component preview = Component.literal(HexHandling.parse(state.hexCode()) + " ").withStyle(ChatFormatting.ITALIC);

            graphics.text(font, unicodeHex, x, y, 0xFF_AAAAAA, true);
            graphics.text(font, preview, x, y + descent, 0xFF_AAAAAA, true);
        };
    }
}