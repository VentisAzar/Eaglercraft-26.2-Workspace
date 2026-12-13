package mezz.jei.api.gui.handlers;

import java.util.Arrays;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.renderer.Rect2i;

public interface IGuiClickableArea {
   Rect2i getArea();

   default boolean isTooltipEnabled() {
      return true;
   }

   default void getTooltip(ITooltipBuilder tooltip) {
   }

   void onClick(IFocusFactory var1, IRecipesGui var2);

   static IGuiClickableArea createBasic(int xPos, int yPos, int width, int height, IRecipeType<?>... recipeTypes) {
      final Rect2i area = new Rect2i(xPos, yPos, width, height);
      final List<IRecipeType<?>> recipeTypesList = Arrays.asList(recipeTypes);
      return new IGuiClickableArea() {
         @Override
         public Rect2i getArea() {
            return area;
         }

         @Override
         public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
            recipesGui.showTypes(recipeTypesList);
         }
      };
   }
}
