package aesh.kai.render;

import aesh.kai.state.CompositionState;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;

public class TextOverlay {
    private static final int SIGN_TITLE_Y = 10;

    public static void register(final CompositionState state) {
        ClientGuiEvent.INIT_POST.register((screen, screenAccess) -> {
            if(screen instanceof AbstractSignEditScreen signEditScreen) {
                screenAccess.addRenderableOnly(getSignRenderable(signEditScreen, state));
            }
        });
    }

    private static Renderable getSignRenderable(final AbstractSignEditScreen screen, final CompositionState state) {
        return graphics -> {
            final Font font = Minecraft.getInstance().font;
            final int x = screen.width / 2 - font.width(screen.getTitle()) / 2;
            final int y = SIGN_TITLE_Y + font.lineHeight + 4; // 4 as font descent

            final Component text = Component.literal(state.signHexSoFar).withStyle(ChatFormatting.UNDERLINE);

            graphics.text(font, text, x, y, 0xFF_AAAAAA, true);
        };
    }
}

