package aesh.kai;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

import static aesh.kai.Globals.isComposing;

public class Unipose {
    public static final String MOD_ID = "unipose";

    public static void init() {
        ClientGuiEvent.INIT_PRE.register((screen, _) -> {
            Globals.reset();

            if(screen instanceof AbstractSignEditScreen) {
                // TODO: sign stuff ~
                return null;
            }

            if(!(screen.getFocused() instanceof EditBox editBox)) return null;

            ClientScreenInputEvent.KEY_PRESSED_PRE.register((_, s, keyEvent) -> {
                if(!isComposing) {
                    if(HexHandling.isTrigger(keyEvent) && KeyHandling.startComposing(s))
                        return EventResult.interruptTrue();
                    return EventResult.interruptFalse();
                }
                return KeyHandling.handleEditBoxKey(keyEvent, s);
            });

            return null;
        });
    }
}
