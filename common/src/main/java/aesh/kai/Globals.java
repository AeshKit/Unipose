package aesh.kai;

import net.minecraft.client.gui.components.EditBox;

public class Globals {
    // 8 for parity, even though 0x10FFFF is the biggest value
    public static final int MAX_UNICODE_HEX_DIGITS = 8;

    public static boolean isComposing = false;
    public static EditBox target = null;
    public static int startPos = -1;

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
