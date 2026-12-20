package aesh.kai;

import static aesh.kai.Unipose.startPos;
import static aesh.kai.Unipose.target;
import static aesh.kai.Unipose.isComposing;

public class GlobalsHandling {
    public static void stopComposing() {
        if(target != null) target.deleteCharsToPos(startPos);
        reset();
    }

    public static void reset() {
        isComposing = false;
        target = null;
        startPos = -1;
    }
}
