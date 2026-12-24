package aesh.kai.mixin;

import aesh.kai.Unipose;
import aesh.kai.state.CompositionState;
import aesh.kai.state.MultiLineTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Janky-ass solution since there's no text formatting in MultiLines
@Mixin(MultiLineEditBox.class)
public abstract class MultiLineEditBoxMixin {
    @Unique
    private final int UNDERLINE_Y_OFFSET = 4;

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void underline(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        final CompositionState state = Unipose.state;
        // No instance of 2 multilines in vanilla [ I think ], so the multiLineEditBox == this check is for mod compat
        if(!(state.target instanceof MultiLineTarget(MultiLineEditBox multiLineEditBox)) || multiLineEditBox != (Object)this || !state.isComposing()) return;

        final Font font = Minecraft.getInstance().font;
        final String value = multiLineEditBox.getValue();
        final var field = ((MultiLineEditBoxAccessor) multiLineEditBox).getTextField();
        final int width = ((MultiLineTextFieldAccessor) field).getWidth();
        final int end = field.cursor();
        final int[] line = {0};

        font.getSplitter().splitLines(value, width, Style.EMPTY, false, (_, begin, lineEnd) -> {
            final int from = Math.max(state.startPos, begin);
            final int to = Math.min(end, lineEnd);
            if(from < to) {
                final int x = multiLineEditBox.getX() + UNDERLINE_Y_OFFSET + font.width(value.substring(begin, from));
                final int y = multiLineEditBox.getY() + UNDERLINE_Y_OFFSET + (line[0] + 1) * font.lineHeight - 1;
                graphics.fill(x, y, x + font.width(value.substring(from, to)), y + 1, ((MultiLineEditBoxAccessor)multiLineEditBox).getTextColor());
            }
            line[0]++;
        });
    }
}