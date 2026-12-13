package mezz.jei.gui.input;

import java.util.stream.Stream;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import net.minecraft.client.Minecraft;

public class IngredientFocusSource {
   private final GuiInputScene inputScene;

   public IngredientFocusSource(GuiInputScene inputScene) {
      this.inputScene = inputScene;
   }

   public Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(UserInput input, IInternalKeyMappings keyBindings) {
      double mouseX = input.getMouseX();
      double mouseY = input.getMouseY();
      Stream<IClickableIngredientInternal<?>> stream = this.getIngredientUnderMouse(mouseX, mouseY);
      if (isConflictingVanillaMouseButton(input, keyBindings)) {
         stream = stream.filter(IClickableIngredientInternal::canClickToFocus);
      }

      return stream;
   }

   Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double mouseX, double mouseY) {
      return this.inputScene.getFocusSources(mouseX, mouseY).flatMap(source -> source.getIngredientUnderMouse(mouseX, mouseY));
   }

   private static boolean isConflictingVanillaMouseButton(UserInput input, IInternalKeyMappings keyBindings) {
      Minecraft minecraft = Minecraft.getInstance();
      return input.is(keyBindings.getLeftClick()) || input.is(minecraft.options.keyPickItem) || input.is(keyBindings.getRightClick());
   }
}
