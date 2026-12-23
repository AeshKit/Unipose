package aesh.kai.state;

import aesh.kai.mixin.MultiLineEditBoxAccessor;
import aesh.kai.mixin.MultiLineTextFieldAccessor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;

public record MultiLineTarget(MultiLineEditBox multiLineEditBox) implements TextTarget {
    private MultilineTextField field() { return ((MultiLineEditBoxAccessor) multiLineEditBox).getTextField(); }
    public String getValue() { return field().value(); }
    public int getCursorPosition() { return field().cursor(); }
    public String getSelectedText() { return field().getSelectedText(); }
    public void insertText(String text) { field().insertText(text); }
    public void deleteCharsToPos(int pos) { field().deleteText(pos - field().cursor()); }
    public void setHighlightPos(int pos) { ((MultiLineTextFieldAccessor) field()).setSelectCursor(pos); }
}