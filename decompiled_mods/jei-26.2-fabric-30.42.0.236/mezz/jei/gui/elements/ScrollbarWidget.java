package mezz.jei.gui.elements;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.Optional;
import mezz.jei.common.gui.elements.Scrollbar;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public final class ScrollbarWidget implements IInputTarget {
   private final IScrollbarController controller;
   private final Scrollbar scrollbar = new Scrollbar(ImmutableRect2i.EMPTY);

   public ScrollbarWidget(IScrollbarController controller) {
      this.controller = controller;
   }

   public void updateBounds(ImmutableRect2i area) {
      this.scrollbar.updateBounds(area);
      if (area.isEmpty()) {
         this.scrollbar.stopDrag();
      }
   }

   public void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      if (!this.scrollbar.getArea().isEmpty()) {
         int hiddenAmount = this.controller.getHiddenScrollAmount();
         if (this.scrollbar.isDragging()) {
            graphics.requestCursor(CursorTypes.RESIZE_NS);
         } else if (this.scrollbar.isMouseOver(mouseX, mouseY)) {
            if (hiddenAmount > 0) {
               graphics.requestCursor(CursorTypes.POINTING_HAND);
            } else {
               graphics.requestCursor(CursorTypes.NOT_ALLOWED);
            }
         }

         this.scrollbar.draw(graphics, this.controller.getVisibleScrollAmount(), hiddenAmount, this.controller.getScrollOffsetY());
      }
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      if (!input.is(keyBindings.getLeftClick())) {
         return Optional.empty();
      }

      Scrollbar.ScrollResult result = this.scrollbar
         .startDrag(
            input.getMouseX(),
            input.getMouseY(),
            this.controller.getVisibleScrollAmount(),
            this.controller.getHiddenScrollAmount(),
            this.controller.getScrollOffsetY()
         );
      return !this.apply(result) ? Optional.empty() : Optional.of(MouseDrag.forWidget(this::drag, this::resetInput));
   }

   private void drag(double mouseX, double mouseY, Key mouseKey, double dragX, double dragY) {
      if (mouseKey.getValue() == 0) {
         this.apply(
            this.scrollbar
               .dragTo(mouseY, this.controller.getVisibleScrollAmount(), this.controller.getHiddenScrollAmount(), this.controller.getScrollOffsetY())
         );
      }
   }

   private boolean apply(Scrollbar.ScrollResult result) {
      if (!result.handled()) {
         return false;
      }

      this.controller.setScrollOffsetY(result.scrollOffsetY());
      return true;
   }

   @Override
   public void resetInput() {
      this.scrollbar.stopDrag();
   }
}
