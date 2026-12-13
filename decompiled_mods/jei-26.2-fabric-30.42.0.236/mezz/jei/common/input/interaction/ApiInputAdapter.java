package mezz.jei.common.input.interaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Optional;
import java.util.function.Supplier;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.util.MathUtil;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;

public final class ApiInputAdapter {
   private ApiInputAdapter() {
   }

   public static Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys, IJeiInputHandler handler) {
      if (handler instanceof IInputTarget target) {
         return target.beginInput(screen, input, keys);
      } else if (!handler.handleInput(input.getMouseX(), input.getMouseY(), input)) {
         return Optional.empty();
      } else {
         return input.isKeyboardInput()
            ? Optional.of(ConsumedInput.INSTANCE)
            : Optional.of(new InputAction(release -> handler.handleInput(release.getMouseX(), release.getMouseY(), release)));
      }
   }

   public static Optional<IInputInteraction> beginInputRelativeTo(
      Screen screen, UserInput input, IInternalKeyMappings keys, IInputTarget target, Supplier<ScreenRectangle> area
   ) {
      ScreenRectangle bounds = area.get();
      return !MathUtil.contains(bounds, input.getMouseX(), input.getMouseY())
         ? Optional.empty()
         : target.beginInput(screen, relative(input, bounds), keys).map(interaction -> new ApiInputAdapter.RelativeInteraction(interaction, area));
   }

   private static UserInput relative(UserInput input, ScreenRectangle area) {
      return input.withMousePosition(input.getMouseX() - area.left(), input.getMouseY() - area.top());
   }

   @FunctionalInterface
   public interface IMouseDragHandler {
      boolean handleMouseDragged(double var1, double var3, Key var5, double var6, double var8);
   }

   private record RelativeInteraction(IInputInteraction interaction, Supplier<ScreenRectangle> area) implements IInputInteraction {
      @Override
      public void complete(UserInput input) {
         this.interaction.complete(ApiInputAdapter.relative(input, this.area.get()));
      }

      @Override
      public void drag(double mouseX, double mouseY, Key button, double dragX, double dragY) {
         ScreenRectangle current = this.area.get();
         this.interaction.drag(mouseX - current.left(), mouseY - current.top(), button, dragX, dragY);
      }

      @Override
      public boolean capturesMouseMovement() {
         return this.interaction.capturesMouseMovement();
      }

      @Override
      public void cancel() {
         this.interaction.cancel();
      }

      @Override
      public boolean keepsCaptureOnRepeatedPress() {
         return this.interaction.keepsCaptureOnRepeatedPress();
      }
   }
}
