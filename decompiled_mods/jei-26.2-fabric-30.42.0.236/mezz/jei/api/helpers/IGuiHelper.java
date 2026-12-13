package mezz.jei.api.helpers;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.ITickTimer;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IGuiHelper {
   default IDrawableStatic createDrawable(Identifier id, int u, int v, int width, int height) {
      return this.drawableBuilder(id, u, v, width, height).build();
   }

   IDrawableBuilder drawableBuilder(Identifier var1, int var2, int var3, int var4, int var5);

   @Deprecated(since = "30.11.0", forRemoval = true)
   IDrawableStatic createDrawableSprite(TextureAtlas var1, Identifier var2);

   default IDrawableStatic createDrawableSprite(TextureAtlas textureAtlas, Identifier spriteId, int width, int height) {
      return this.createDrawableSprite(textureAtlas, spriteId);
   }

   IScalableDrawable createScalableDrawableSprite(TextureAtlas var1, Identifier var2);

   IDrawableAnimated createAnimatedDrawable(IDrawableStatic var1, int var2, IDrawableAnimated.StartDirection var3, boolean var4);

   IDrawableAnimated createAnimatedDrawable(IDrawableStatic var1, ITickTimer var2, IDrawableAnimated.StartDirection var3);

   IDrawableStatic getSlotDrawable();

   IDrawableStatic getOutputSlot();

   IDrawableStatic getRecipeArrow();

   IDrawableStatic getRecipeArrowFilled();

   IDrawableAnimated createAnimatedRecipeArrow(int var1);

   IDrawableStatic getRecipePlusSign();

   IDrawableStatic getRecipeFlameFilled();

   IDrawableStatic getRecipeFlameEmpty();

   IDrawableAnimated createAnimatedRecipeFlame(int var1);

   IDrawableStatic createBlankDrawable(int var1, int var2);

   default IDrawable createDrawableItemStack(ItemStack ingredient) {
      return this.createDrawableIngredient(VanillaTypes.ITEM_STACK, ingredient);
   }

   default IDrawable createDrawableItemLike(ItemLike itemLike) {
      return this.createDrawableIngredient(VanillaTypes.ITEM_STACK, itemLike.asItem().getDefaultInstance());
   }

   <V> IDrawable createDrawableIngredient(IIngredientType<V> var1, V var2);

   <V> IDrawable createDrawableIngredient(ITypedIngredient<V> var1);

   <V> IDrawable createDrawableIngredient(IIngredientRenderer<V> var1, V var2);

   IRecipeSlotDrawable createRecipeSlotDrawable(RecipeIngredientRole var1, List<Optional<ITypedIngredient<?>>> var2, Set<Integer> var3, int var4);

   IRecipeSlotDrawable createRecipeSlotDrawable(RecipeIngredientRole var1, Consumer<IIngredientAcceptor<?>> var2, Set<Integer> var3, int var4);

   ICraftingGridHelper createCraftingGridHelper();

   IScrollBoxWidget createScrollBoxWidget(int var1, int var2, int var3, int var4);

   ITickTimer createTickTimer(int var1, int var2, boolean var3);
}
