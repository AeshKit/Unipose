package aesh.kai.state;

import aesh.kai.mixin.EditBoxAccessor;
import net.minecraft.client.gui.components.EditBox;

public record EditBoxTarget(EditBox editBox) implements TextTarget {
    public String getValue() { return editBox.getValue(); }
    public int getCursorPosition() { return editBox.getCursorPosition(); }
    public String getSelectedText() { return editBox.getHighlighted(); }
    public void insertText(String text) { editBox.insertText(text); }
    public void deleteCharsToPos(int pos) { editBox.deleteCharsToPos(pos); }
    public void setHighlightPos(int pos) { editBox.setHighlightPos(pos); }

    public boolean fits(String text) {
        final EditBoxAccessor accessor = (EditBoxAccessor) editBox;
        final String value = editBox.getValue();
        if(text.length() > accessor.getMaxLength() - value.length()) return false;

        final String newValue = new StringBuilder(value).insert(editBox.getCursorPosition(), text).toString();
        return accessor.callCanChangeValueTo(newValue);
    }
}