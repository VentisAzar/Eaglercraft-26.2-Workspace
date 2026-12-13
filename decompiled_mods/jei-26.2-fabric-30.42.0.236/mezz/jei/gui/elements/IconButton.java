package mezz.jei.gui.elements;

import java.util.Optional;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public final class IconButton {
   private final InternalIconButton button;
   private final IIconButtonController controller;
   private ImmutableRect2i area;

   public IconButton(IIconButtonController controller) {
      this(controller, ImmutableRect2i.EMPTY);
   }

   public IconButton(IIconButtonController controller, ImmutableRect2i area) {
      this.controller = controller;
      this.button = new InternalIconButton();
      this.area = area;
      this.controller.initState(this.button);
   }

   public void updateBounds(ImmutableRect2i area) {
      this.button.updateBounds(area);
      this.area = area;
   }

   public void setForcePressed(boolean forcePressed) {
      this.button.setForcePressed(forcePressed);
   }

   public ImmutableRect2i getArea() {
      return this.area;
   }

   public void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (!this.area.isEmpty()) {
         this.button.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
         this.controller.drawExtras(guiGraphics, this.area.toMutable(), mouseX, mouseY, partialTicks);
      }
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.button.visible && this.area.contains(mouseX, mouseY);
   }

   public IInputTarget createInputHandler() {
      return new IconButton.ButtonInputHandler(this.button, this.controller);
   }

   public void tick() {
      this.controller.updateState(this.button);
   }

   public void drawTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      if (this.isMouseOver(mouseX, mouseY)) {
         JeiTooltip tooltip = new JeiTooltip();
         this.controller.getTooltips(tooltip);
         tooltip.draw(guiGraphics, mouseX, mouseY);
      }
   }

   public boolean isVisible() {
      return this.button.visible;
   }

   public int getX() {
      return this.area.getX();
   }

   public int getY() {
      return this.area.getY();
   }

   public int getWidth() {
      return this.area.getWidth();
   }

   public int getHeight() {
      return this.area.getHeight();
   }

   private static class ButtonInputHandler implements IInputTarget {
      private final InternalIconButton button;
      private final IIconButtonController controller;

      public ButtonInputHandler(InternalIconButton button, IIconButtonController controller) {
         this.button = button;
         this.controller = controller;
      }

      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
         boolean hit = input.ifMouseEvent(
            (event, ignoredDoubleClick) -> this.button.isActive()
               && this.button.isMouseOver(event.x(), event.y())
               && this.button.isValidClickButton(event.buttonInfo())
         );
         if (!hit) {
            return Optional.empty();
         }

         this.button.setPressed(true);
         this.controller.onPress(input);
         return Optional.of(new IconButton.ButtonPress(this.button, this.controller));
      }

      @Override
      public void resetInput() {
         this.button.setPressed(false);
      }
   }

   private record ButtonPress(InternalIconButton button, IIconButtonController controller) implements IInputInteraction {
      @Override
      public void complete(UserInput input) {
         this.button.setPressed(false);
         if (this.button.isActive() && this.button.isMouseOver(input.getMouseX(), input.getMouseY())) {
            this.button.playDownSound(Minecraft.getInstance().getSoundManager());
            if (this.controller.onPress(input)) {
               this.controller.updateState(this.button);
            }
         }
      }

      @Override
      public void cancel() {
         this.button.setPressed(false);
      }
   }
}
