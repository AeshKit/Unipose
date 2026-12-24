package aesh.kai.state;

public class CompositionState {
    public TextTarget target = null;
    public boolean isSignComposing = false;
    public int startPos = -1;
    public String buffer = "";

    public boolean isComposing() {
        return target != null;
    }

    public String hexCode() {
        final String hex = isBuffered() ?
                buffer.substring(1) :
                target.getValue().substring(startPos + 1, target.getCursorPosition());
        return hex.isEmpty() ? "u" : hex;
    }

    public boolean isBuffered() {
        return !buffer.isEmpty();
    }

    public void reset() {
        target = null;
        isSignComposing = false;
        startPos = -1;
        buffer = "";
    }
}