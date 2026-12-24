package aesh.kai.mixin;

import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EditBox.class)
public interface EditBoxAccessor {
    @Accessor("displayPos") int getDisplayPos();
    @Accessor("textX") int getTextX();
    @Accessor("maxLength") int getMaxLength();
    @Invoker("canChangeValueTo") boolean callCanChangeValueTo(String newValue);
}