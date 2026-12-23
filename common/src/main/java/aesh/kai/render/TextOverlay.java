package aesh.kai.render;

import aesh.kai.mixin.EditBoxAccessor;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import aesh.kai.state.manip.HexHandling;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;

public class TextOverlay {
    private static final int SIGN_TITLE_Y = 10;

    public static void register(final CompositionState state) {
        ClientGuiEvent.INIT_POST.register((_, screenAccess) -> screenAccess.addRenderableOnly(getSignRenderable(state)));

        ClientGuiEvent.INIT_POST.register((_, screenAccess) -> screenAccess.addRenderableOnly(getEditBoxRenderable(state)));
    }

    private static Renderable getEditBoxRenderable(final CompositionState state) {
        return graphics -> {
            if(!state.isComposing() || !(state.target instanceof EditBoxTarget(EditBox editBox))) return;
            final Font font = Minecraft.getInstance().font;

            final int displayPos = Math.min(((EditBoxAccessor) editBox).getDisplayPos(), state.startPos);
            final int textX = ((EditBoxAccessor) editBox).getTextX();
            final int x = textX + font.width(state.target.getValue().substring(displayPos, state.startPos));
            final int y = editBox.getY() - font.lineHeight - 6 < 0 ?
                    editBox.getY() + 2 * font.lineHeight + 4 :
                    editBox.getY() - font.lineHeight - 4;

            final Component hex = Component.literal(HexHandling.parse(state.hexCode())).withStyle(ChatFormatting.ITALIC);

            graphics.fill(x - 2, y - 2, x + font.width(hex) + 2, y + font.lineHeight + 2, 0x80_000000);
            graphics.text(font, hex, x, y, 0xFF_EEEEEE);
        };
    }

    private static Renderable getSignRenderable(final CompositionState state) {
        return graphics -> {
            if(!state.isSignComposing()) return;
            final Font font = Minecraft.getInstance().font;
            final int x = state.sign.width / 2 - font.width(state.sign.getTitle()) / 2;
            final int descent = font.lineHeight + 4;
            final int y = SIGN_TITLE_Y + descent;

            final Component unicodeHex = Component.literal(state.signHexSoFar).withStyle(ChatFormatting.UNDERLINE);
            final Component preview = Component.literal(HexHandling.parse(state.signHexCode()) + " ").withStyle(ChatFormatting.ITALIC);

            graphics.text(font, unicodeHex, x, y, 0xFF_AAAAAA, true);
            graphics.text(font, preview, x, y + descent, 0xFF_AAAAAA, true);
        };
    }
}