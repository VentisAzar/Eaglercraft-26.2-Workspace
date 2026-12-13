package mezz.jei.gui.bookmarks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.List;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.codecs.EnumCodec;
import mezz.jei.common.transfer.RecipeTransferService;
import net.minecraft.resources.Identifier;

public final class BookmarkCodec {
   private BookmarkCodec() {
   }

   public static MapCodec<IBookmark> create(
      ICodecHelper codecHelper,
      IIngredientManager ingredientManager,
      IRecipeManager recipeManager,
      RecipeTransferService recipeTransferService,
      BookmarkFactory bookmarkFactory
   ) {
      MapCodec<? extends IngredientBookmark<?>> ingredientBookmarkCodec = createIngredientBookmarkCodec(codecHelper, bookmarkFactory);
      MapCodec<? extends RecipeBookmark<?, ?>> recipeBookmarkCodec = createRecipeBookmarkCodec(
         codecHelper, ingredientManager, recipeManager, recipeTransferService
      );
      return EnumCodec.create(BookmarkType.class).dispatchMap("bookmarkType", IBookmark::getType, type -> {
         return switch (type) {
            case INGREDIENT -> ingredientBookmarkCodec;
            case RECIPE -> recipeBookmarkCodec;
         };
      });
   }

   private static MapCodec<? extends IngredientBookmark<?>> createIngredientBookmarkCodec(ICodecHelper codecHelper, BookmarkFactory bookmarkFactory) {
      return codecHelper.getTypedIngredientCodec().xmap(bookmarkFactory::create, IngredientBookmark::getIngredient);
   }

   private static MapCodec<? extends RecipeBookmark<?, ?>> createRecipeBookmarkCodec(
      ICodecHelper codecHelper, IIngredientManager ingredientManager, IRecipeManager recipeManager, RecipeTransferService recipeTransferService
   ) {
      return codecHelper.getRecipeTypeCodec(recipeManager).dispatchMap("recipeType", bookmark -> bookmark.getRecipeCategory().getRecipeType(), recipeType -> {
         IRecipeCategory<?> recipeCategory = recipeManager.getRecipeCategory(recipeType);
         return createRecipeBookmarkCodec(recipeCategory, codecHelper, recipeManager, ingredientManager, recipeTransferService).fieldOf("recipe");
      });
   }

   private static <R> Codec<? extends RecipeBookmark<R, ?>> createRecipeBookmarkCodec(
      IRecipeCategory<R> recipeCategory,
      ICodecHelper codecHelper,
      IRecipeManager recipeManager,
      IIngredientManager ingredientManager,
      RecipeTransferService recipeTransferService
   ) {
      return recipeCategory.getCodec(codecHelper, recipeManager).flatXmap(recipe -> {
         Identifier recipeUid = recipeCategory.getIdentifier((R)recipe);
         if (recipeUid == null) {
            return DataResult.error(() -> "Recipe has no registry name");
         }

         IIngredientSupplier ingredients = recipeManager.getRecipeIngredients(recipeCategory, (R)recipe);
         List<ITypedIngredient<?>> outputs = ingredients.getIngredients(RecipeIngredientRole.OUTPUT);
         boolean displayIsOutput;
         ITypedIngredient<?> displayIngredient;
         if (!outputs.isEmpty()) {
            displayIngredient = outputs.getFirst();
            displayIsOutput = true;
         } else {
            List<ITypedIngredient<?>> inputs = ingredients.getIngredients(RecipeIngredientRole.INPUT);
            if (inputs.isEmpty()) {
               return DataResult.error(() -> "Recipe has no inputs or outputs");
            }

            displayIngredient = inputs.getFirst();
            displayIsOutput = false;
         }

         displayIngredient = ingredientManager.normalizeTypedIngredient(displayIngredient);
         RecipeBookmark<R, ?> bookmark = new RecipeBookmark<>(recipeCategory, (R)recipe, recipeUid, displayIngredient, displayIsOutput, recipeTransferService);
         return DataResult.success(bookmark);
      }, bookmark -> {
         R recipe = (R)bookmark.getRecipe();
         return DataResult.success(recipe);
      });
   }
}
