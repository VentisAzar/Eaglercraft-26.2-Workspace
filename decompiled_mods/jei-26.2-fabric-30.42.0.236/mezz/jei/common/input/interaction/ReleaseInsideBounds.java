package mezz.jei.common.input.interaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import mezz.jei.common.input.IMouseOverable;
import mezz.jei.common.input.UserInput;

public record ReleaseInsideBounds(IInputInteraction interaction, IMouseOverable bounds) implements IInputInteraction {
   @Override
   public void complete(UserInput input) {
      if (this.bounds.isMouseOver(input.getMouseX(), input.getMouseY())) {
         this.interaction.complete(input);
      } else {
         this.interaction.cancel();
      }
   }

   @Override
   public void drag(double mouseX, double mouseY, Key button, double dragX, double dragY) {
      this.interaction.drag(mouseX, mouseY, button, dragX, dragY);
   }

   @Override
   public boolean capturesMouseMovement() {
      return this.interaction.capturesMouseMovement();
   }

   @Override
   public boolean keepsCaptureOnRepeatedPress() {
      return this.interaction.keepsCaptureOnRepeatedPress();
   }

   @Override
   public void cancel() {
      this.interaction.cancel();
   }
}
