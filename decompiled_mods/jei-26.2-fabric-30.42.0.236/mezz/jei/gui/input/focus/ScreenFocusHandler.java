package mezz.jei.gui.input.focus;

import mezz.jei.common.util.ReflectionUtil;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public class ScreenFocusHandler implements IFocusHandler {
   private static final ReflectionUtil reflectionUtil = new ReflectionUtil();
   private final Screen screen;
   private final @Nullable IFocusHandler focusedElement;
   private final @Nullable GuiEventListener storedInScreenFocus;

   public static @Nullable ScreenFocusHandler create(Screen screen) {
      GuiEventListener focused = screen.getFocused();
      IFocusHandler focusedElement;
      GuiEventListener storedInScreenFocus;
      if (focused != null) {
         focusedElement = GuiEventListenerFocusHandler.create(focused);
         storedInScreenFocus = focused;
      } else {
         EditBox editBox = reflectionUtil.getFieldWithClass(screen, EditBox.class).filter(AbstractWidget::isFocused).findFirst().orElse(null);
         if (editBox == null) {
            return null;
         }

         focusedElement = GuiEventListenerFocusHandler.create(editBox);
         storedInScreenFocus = null;
      }

      return new ScreenFocusHandler(screen, focusedElement, storedInScreenFocus);
   }

   public ScreenFocusHandler(Screen screen, @Nullable IFocusHandler focusedElement, @Nullable GuiEventListener storedInScreenFocus) {
      this.screen = screen;
      this.focusedElement = focusedElement;
      this.storedInScreenFocus = storedInScreenFocus;
   }

   @Override
   public void unFocus() {
      if (this.focusedElement != null) {
         this.focusedElement.unFocus();
         if (this.storedInScreenFocus != null) {
            this.screen.setFocused(null);
         }
      }
   }

   @Override
   public void focus() {
      if (this.focusedElement != null) {
         this.focusedElement.focus();
         if (this.storedInScreenFocus != null) {
            this.screen.setFocused(this.storedInScreenFocus);
         }
      }
   }
}
