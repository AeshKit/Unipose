package aesh.kai.mixin;

import aesh.kai.Unipose;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @Inject(method = "applyFormat", at = @At("RETURN"), cancellable = true)
    private void compositionFormat(String text, int offset, CallbackInfoReturnable<FormattedCharSequence> cir) {
        final CompositionState state = Unipose.state;
        if(!(state.target instanceof EditBoxTarget(EditBox editBox)) || editBox != (Object)this) return;

        final int start = Math.clamp(state.startPos - offset, 0, text.length());
        final int end = Math.clamp(state.target.getCursorPosition() - offset, start, text.length());

        if(start == end) return;

        // Calling this inside of setReturnValue crashes your game :3
        // [ miau ~ ]
        final FormattedCharSequence original = cir.getReturnValue();

        cir.setReturnValue(sink -> {
            final int[] index = {0};
            return original.accept((position, style, codePoint) -> {
                final int i = index[0];
                index[0] += Character.charCount(codePoint);

                if(i >= start && i < end)
                    style = state.isBuffered() ? style.withItalic(true) : style.withUnderlined(true);

                return sink.accept(position, style, codePoint);
            });
        });
    }
}