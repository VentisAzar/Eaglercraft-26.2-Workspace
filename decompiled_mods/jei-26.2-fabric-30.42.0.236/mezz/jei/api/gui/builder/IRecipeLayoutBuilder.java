package mezz.jei.api.gui.builder;

import java.util.Collection;
import mezz.jei.api.recipe.RecipeIngredientRole;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeLayoutBuilder {
   default IRecipeSlotBuilder addInputSlot(int x, int y) {
      return this.addSlot(RecipeIngredientRole.INPUT).setPosition(x, y);
   }

   default IRecipeSlotBuilder addInputSlot() {
      return this.addSlot(RecipeIngredientRole.INPUT);
   }

   default IRecipeSlotBuilder addOutputSlot(int x, int y) {
      return this.addSlot(RecipeIngredientRole.OUTPUT).setPosition(x, y);
   }

   default IRecipeSlotBuilder addOutputSlot() {
      return this.addSlot(RecipeIngredientRole.OUTPUT);
   }

   default IRecipeSlotBuilder addSlot(RecipeIngredientRole role, int x, int y) {
      return this.addSlot(role).setPosition(x, y);
   }

   IRecipeSlotBuilder addSlot(RecipeIngredientRole var1);

   IIngredientAcceptor<?> addInvisibleIngredients(RecipeIngredientRole var1);

   void moveRecipeTransferButton(int var1, int var2);

   void setShapeless();

   void setShapeless(int var1, int var2);

   void createFocusLink(IIngredientAcceptor<?>... var1);

   void createFocusLink(Collection<? extends IIngredientAcceptor<?>> var1);
}
