package aesh.kai;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;

import java.util.List;

public class SignAccessor {
    public static EditBox getFocusedEditBox(Screen screen) {
        return (screen != null && screen.getFocused() instanceof EditBox editBox) ? editBox : null;
    }

    public static List<EditBox> all(AbstractSignEditScreen screen) {
        return screen.children().stream()
                .filter(EditBox.class::isInstance)
                .map(EditBox.class::cast)
                .toList();
    }
}
