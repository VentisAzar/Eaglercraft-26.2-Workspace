package dev.isxander.controlify.api.buttonguide;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;

@FunctionalInterface
public interface ButtonGuidePredicate<T> {
   @Deprecated
   ButtonGuidePredicate<AbstractButton> ALWAYS = btn -> true;
   @Deprecated
   ButtonGuidePredicate<AbstractButton> FOCUS_ONLY = AbstractWidget::isFocused;

   boolean shouldDisplay(T button);

   static <T extends AbstractWidget> ButtonGuidePredicate<T> focusOnly() {
      return AbstractWidget::isFocused;
   }

   static <T> ButtonGuidePredicate<T> always() {
      return btn -> true;
   }
}
