package mezz.jei.gui.input.handlers;

import java.util.Optional;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.api.runtime.IScreenHelper;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class GuiAreaInputHandler implements IInputTarget {
   private final IFocusFactory focusFactory;
   private final IScreenHelper screenHelper;
   private final IRecipesGui recipesGui;

   public GuiAreaInputHandler(IScreenHelper screenHelper, IRecipesGui recipesGui, IFocusFactory focusFactory) {
      this.focusFactory = focusFactory;
      this.screenHelper = screenHelper;
      this.recipesGui = recipesGui;
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      if (input.is(keyBindings.getLeftClick()) && screen instanceof AbstractContainerScreen<?> guiContainer) {
         if (!guiContainer.getMenu().getCarried().isEmpty()) {
            return Optional.empty();
         }

         IGuiProperties guiProperties = this.screenHelper.getGuiProperties(screen).orElse(null);
         if (guiProperties == null) {
            return Optional.empty();
         }

         int guiLeft = guiProperties.guiLeft();
         int guiTop = guiProperties.guiTop();
         double guiMouseX = input.getMouseX() - guiLeft;
         double guiMouseY = input.getMouseY() - guiTop;
         return this.screenHelper.getGuiClickableArea(guiContainer, guiMouseX, guiMouseY).findFirst().map(clickableArea -> {
            ImmutableRect2i screenArea = new ImmutableRect2i(clickableArea.getArea()).addOffset(guiLeft, guiTop);
            return InputAction.run(() -> clickableArea.onClick(this.focusFactory, this.recipesGui)).within(screenArea::contains);
         });
      } else {
         return Optional.empty();
      }
   }
}
