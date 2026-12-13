package dev.isxander.controlify.mixins.feature.screenop.impl.elements;

import dev.isxander.controlify.screenop.CustomFocus;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Entry.class)
public abstract class ContainerObjectSelectionListEntryMixin implements CustomFocus {
   @Shadow
   @Nullable
   public abstract GuiEventListener getFocused();

   @Override
   public GuiEventListener getCustomFocus() {
      return this.getFocused();
   }
}
