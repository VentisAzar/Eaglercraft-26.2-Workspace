package dev.isxander.controlify.compatibility.yacl.mixins;

import dev.isxander.yacl3.gui.OptionListWidget;
import dev.isxander.yacl3.gui.WidgetAndType;
import dev.isxander.yacl3.gui.YACLScreen.CategoryTab;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CategoryTab.class)
public interface YACLScreenCategoryTabAccessor {
   @Accessor
   Button getSaveFinishedButton();

   @Accessor
   WidgetAndType<OptionListWidget> getOptionList();
}
