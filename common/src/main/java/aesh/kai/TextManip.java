package aesh.kai;

import static aesh.kai.Globals.stopComposing;
import static aesh.kai.Globals.startPos;
import static aesh.kai.Globals.target;

public class TextManip {
    public static void deleteChar() {
        if(target.getCursorPosition() == startPos + 1) {
            stopComposing();
            return;
        }

        target.deleteCharsToPos(target.getCursorPosition() - 1);
    }
}
