package aesh.kai.state;

public class CompositionState {
    public TextTarget target = null;
    public int startPos = -1;
    public String buffer = "";
    public boolean hasCtrlBeenDownTheWholeTime = false;

    public boolean isComposing() {
        if(target != null && isStale()) reset();
        return target != null;
    }

    public boolean isBuffered() {
        return !buffer.isEmpty();
    }

    private boolean isStale() {
        final String value = target.getValue();
        final int cursor = target.getCursorPosition();
        if(isBuffered()) return cursor < startPos || startPos > value.length();
        return cursor <= startPos || value.charAt(startPos) != 'u';
    }

    public String hexCode() {
        final String hex = isBuffered() ?
                buffer.substring(1) :
                target.getValue().substring(startPos + 1, target.getCursorPosition());
        return hex.isEmpty() ? "u" : hex;
    }

    public void reset() {
        target = null;
        startPos = -1;
        buffer = "";
        hasCtrlBeenDownTheWholeTime = false;
    }
}