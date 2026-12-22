package aesh.kai.mixin;

import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.class)
public interface EditBoxAccessor {
    @Accessor("displayPos") int unipose$getDisplayPos();
    @Accessor("textX") int unipose$getTextX();
}