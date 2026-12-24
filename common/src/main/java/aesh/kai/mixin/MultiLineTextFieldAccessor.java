package aesh.kai.mixin;

import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultilineTextField.class)
public interface MultiLineTextFieldAccessor {
    @Accessor("width") int getWidth();
    @Accessor("selectCursor") void setSelectCursor(int toPos);
    @Invoker("overflowsLineLimit") boolean aesh$overflowsLineLimit(String newValue);
}
