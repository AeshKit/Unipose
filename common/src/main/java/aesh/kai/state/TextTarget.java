package aesh.kai.state;

// Shared attributes of EditBox & MultiLineEditBox
public interface TextTarget {
    String getValue();
    int getCursorPosition();
    void insertText(String text);
    void deleteCharsToPos(int pos);
    void setHighlightPos(int pos);
}
