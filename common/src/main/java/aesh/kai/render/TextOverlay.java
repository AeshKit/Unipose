package aesh.kai.render;

import aesh.kai.state.CompositionState;
import aesh.kai.state.HexHandling;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;

public class TextOverlay {
    private static final int SIGN_TITLE_Y = 10;

    public static void register(final CompositionState state) {
        ClientGuiEvent.INIT_POST.register((screen, screenAccess) -> {
            if(screen instanceof AbstractSignEditScreen signEditScreen) {
                screenAccess.addRenderableOnly(getSignRenderable(signEditScreen, state));
            } else if(screen.getFocused() instanceof EditBox editBox) {
                screenAccess.addRenderableOnly(getEditBoxRenderable(editBox, state));
            }
        });
    }

    private static Renderable getEditBoxRenderable(EditBox editBox, CompositionState state) {
        return graphics -> {
            final Font font = Minecraft.getInstance().font;
            final int x = state.target.getCursorPosition(); // probably not as pixel-value :<
            final int y = editBox.getY() - font.lineHeight - 4;

            final Component hex = Component.literal(HexHandling.parse(state.hexCode())).withStyle(ChatFormatting.ITALIC);

            graphics.text(font, hex, x, y, 0xFF_CCCCCC);
        };
    }

    private static Renderable getSignRenderable(final AbstractSignEditScreen screen, final CompositionState state) {
        return graphics -> {
            if(!state.isSignComposing()) return;
            final Font font = Minecraft.getInstance().font;
            final int x = screen.width / 2 - font.width(screen.getTitle()) / 2;
            final int descent = font.lineHeight + 4;
            final int y = SIGN_TITLE_Y + descent;

            final Component unicodeHex = Component.literal(state.signHexSoFar).withStyle(ChatFormatting.UNDERLINE);
            final Component preview = Component.literal(HexHandling.parse(state.signHexCode()) + " ").withStyle(ChatFormatting.ITALIC);

            graphics.text(font, unicodeHex, x, y, 0xFF_AAAAAA, true);
            graphics.text(font, preview, x, y + descent, 0xFF_AAAAAA, true);
        };
    }
}

