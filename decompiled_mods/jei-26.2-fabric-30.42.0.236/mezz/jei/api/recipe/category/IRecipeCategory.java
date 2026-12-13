package mezz.jei.api.recipe.category;

import com.mojang.serialization.Codec;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jspecify.annotations.Nullable;

public interface IRecipeCategory<T> {
   IRecipeType<T> getRecipeType();

   Component getTitle();

   int getWidth();

   int getHeight();

   @Nullable IDrawable getIcon();

   void setRecipe(IRecipeLayoutBuilder var1, T var2, IFocusGroup var3);

   default void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, IFocusGroup focuses) {
   }

   default void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
   }

   default void onDisplayedIngredientsUpdate(T recipe, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
   }

   default void getTooltip(ITooltipBuilder tooltip, T recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
   }

   default boolean isHandled(T recipe) {
      return true;
   }

   default @Nullable Identifier getIdentifier(T recipe) {
      return recipe instanceof RecipeHolder<?> recipeHolder ? recipeHolder.id().identifier() : null;
   }

   default List<Identifier> getSourceRecipeIds(T recipe) {
      Identifier identifier = this.getIdentifier(recipe);
      return identifier == null ? List.of() : List.of(identifier);
   }

   @Deprecated(since = "27.0.0", forRemoval = true)
   default @Nullable Identifier getRegistryName(T recipe) {
      return this.getIdentifier(recipe);
   }

   default Codec<T> getCodec(ICodecHelper codecHelper, IRecipeManager recipeManager) {
      IRecipeType<T> recipeType = this.getRecipeType();
      return RecipeHolder.class.isAssignableFrom(recipeType.getRecipeClass())
         ? codecHelper.getRecipeHolderCodec()
         : codecHelper.getSlowRecipeCategoryCodec(this, recipeManager);
   }

   default boolean needsRecipeBorder() {
      return true;
   }
}
