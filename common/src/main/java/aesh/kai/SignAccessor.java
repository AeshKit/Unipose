package aesh.kai;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

public class SignAccessor {
    public static EditBox getFocusedEditBox(Screen screen) {
        return (screen != null && screen.getFocused() instanceof EditBox editBox) ? editBox : null;
    }
}
