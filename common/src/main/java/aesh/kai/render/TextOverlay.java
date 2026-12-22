package aesh.kai.render;

import aesh.kai.state.CompositionState;
import dev.architectury.event.events.client.ClientGuiEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

public class TextOverlay {
    private static final int SIGN_TITLE_Y = 10;

    public static void register(CompositionState state) {
        ClientGuiEvent.INIT_POST.register((screen, screenAccess) -> {
            if(screen instanceof AbstractSignEditScreen signEditScreen) {
                screenAccess.addRenderableOnly(getSignRenderable(signEditScreen, state));
            }
        });
    }

    private static Renderable getSignRenderable(AbstractSignEditScreen screen, CompositionState state) {
        return graphics -> {
            final Font font = Minecraft.getInstance().font;
            final int x = screen.width / 2 - font.width(screen.getTitle()) / 2;
            final int y = SIGN_TITLE_Y + font.lineHeight + 4; // 2 as font descent

            graphics.text(font, state.signHexSoFar, x, y, 0xFF_AAAAAA, true);
        };
    }
}

