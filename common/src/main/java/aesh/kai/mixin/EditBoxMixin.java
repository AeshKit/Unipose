package aesh.kai.mixin;

import aesh.kai.Unipose;
import aesh.kai.state.CompositionState;
import aesh.kai.state.EditBoxTarget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @Inject(method = "applyFormat", at = @At("HEAD"), cancellable = true)
    private void compositionFormat(String text, int offset, CallbackInfoReturnable<FormattedCharSequence> cir) {
        final CompositionState state = Unipose.state;
        System.out.println(state.target + "\nthis = " + this);
        if(!(state.target instanceof EditBoxTarget)) return;

        final int start = Math.clamp(state.startPos - offset, 0, text.length());
        final int end = Math.clamp(state.target.getCursorPosition() - offset, start, text.length());

        if(start == end) return;

        final MutableComponent hex = Component.literal(text.substring(start, end));
        if(state.isBuffered()) {
            hex.withStyle(ChatFormatting.ITALIC);
            if(!state.isSignComposing) hex.withStyle(ChatFormatting.GRAY);
        } else hex.withStyle(ChatFormatting.UNDERLINE);

        cir.setReturnValue(Component.literal(text.substring(0, start))
                .append(hex)
                .append(Component.literal(text.substring(end)))
                .getVisualOrderText());
    }
}