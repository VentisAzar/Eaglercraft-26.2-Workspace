package mezz.jei.library.helpers;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.codecs.EnumCodec;
import mezz.jei.common.codecs.TupleCodec;
import mezz.jei.common.codecs.TypedIngredientCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import org.jspecify.annotations.Nullable;

public class CodecHelper implements ICodecHelper {
   private static final Codec<RecipeHolder<?>> RECIPE_HOLDER_CODEC = Codec.lazyInitialized(
      () -> {
         RecipeMap recipes = Internal.getClientSyncedRecipes();
         return Codec.either(ResourceKey.codec(Registries.RECIPE), TupleCodec.of(ResourceKey.codec(Registries.RECIPE), Recipe.CODEC))
            .flatXmap(either -> (DataResult)either.map(recipeKey -> {
               RecipeHolder<?> recipeHolder = recipes.byKey(recipeKey);
               return recipeHolder == null ? DataResult.error(() -> "Could not find recipe for key: " + recipeKey) : DataResult.success(recipeHolder);
            }, pair -> {
               ResourceKey<Recipe<?>> recipeKey = (ResourceKey<Recipe<?>>)pair.getFirst();
               Recipe<?> recipe = (Recipe<?>)pair.getSecond();
               if (recipe == null) {
                  return DataResult.error(() -> "Could not find recipe for key: " + recipeKey);
               }

               RecipeHolder<?> recipeHolder = new RecipeHolder(recipeKey, recipe);
               return DataResult.success(recipeHolder);
            }), recipeHolder -> {
               ResourceKey<Recipe<?>> recipeKey = recipeHolder.id();
               RecipeHolder<?> found = recipes.byKey(recipeKey);
               if (recipeHolder.equals(found)) {
                  return DataResult.success(Either.left(recipeKey));
               }

               Recipe<?> recipe = recipeHolder.value();
               return DataResult.success(Either.right(Pair.of(recipeKey, recipe)));
            });
      }
   );
   private final IIngredientManager ingredientManager;
   private final IFocusFactory focusFactory;
   private final Map<IRecipeType<?>, Codec<?>> defaultRecipeCodecs = new HashMap<>();
   private @Nullable Codec<IRecipeType<?>> recipeTypeCodec;

   public CodecHelper(IIngredientManager ingredientManager, IFocusFactory focusFactory) {
      this.ingredientManager = ingredientManager;
      this.focusFactory = focusFactory;
   }

   @Override
   public Codec<IIngredientType<?>> getIngredientTypeCodec() {
      return TypedIngredientCodecs.getIngredientTypeCodec(this.ingredientManager);
   }

   @Override
   public MapCodec<ITypedIngredient<?>> getTypedIngredientCodec() {
      return TypedIngredientCodecs.getIngredientCodec(this.ingredientManager);
   }

   @Override
   public <T> Codec<ITypedIngredient<T>> getTypedIngredientCodec(IIngredientType<T> ingredientType) {
      return TypedIngredientCodecs.getIngredientCodec(ingredientType, this.ingredientManager);
   }

   @Override
   public <T extends RecipeHolder<?>> Codec<T> getRecipeHolderCodec() {
      return RECIPE_HOLDER_CODEC;
   }

   @Override
   public <T> Codec<T> getSlowRecipeCategoryCodec(IRecipeCategory<T> recipeCategory, IRecipeManager recipeManager) {
      IRecipeType<T> recipeType = recipeCategory.getRecipeType();
      Codec<T> codec = (Codec<T>)this.defaultRecipeCodecs.get(recipeType);
      if (codec == null) {
         codec = this.createDefaultRecipeCategoryCodec(recipeManager, recipeCategory);
         this.defaultRecipeCodecs.put(recipeType, codec);
      }

      return codec;
   }

   private <T> Codec<T> createDefaultRecipeCategoryCodec(IRecipeManager recipeManager, IRecipeCategory<T> recipeCategory) {
      Codec<CodecHelper.Data> dataCodec = RecordCodecBuilder.create(
         builder -> builder.group(
               Identifier.CODEC.fieldOf("registryId").forGetter(CodecHelper.Data::registryId),
               this.getTypedIngredientCodec().codec().fieldOf("ingredient").forGetter(CodecHelper.Data::ingredient),
               EnumCodec.create(RecipeIngredientRole.class).fieldOf("ingredient_role").forGetter(CodecHelper.Data::ingredientRole)
            )
            .apply(builder, CodecHelper.Data::new)
      );
      return dataCodec.flatXmap(
         data -> {
            Identifier registryName = data.registryId();
            ITypedIngredient<?> ingredient = data.ingredient();
            IFocus<?> focus = this.focusFactory.createFocus(data.ingredientRole(), ingredient);
            IRecipeType<T> recipeType = recipeCategory.getRecipeType();
            return recipeManager.createRecipeLookup(recipeType)
               .limitFocus(List.of(focus))
               .get()
               .filter(recipe -> registryName.equals(recipeCategory.getIdentifier((T)recipe)))
               .findFirst()
               .<DataResult>map(DataResult::success)
               .orElseGet(() -> DataResult.error(() -> "No recipe found for registry id: " + registryName));
         },
         recipe -> {
            Identifier registryId = recipeCategory.getIdentifier((T)recipe);
            if (registryId == null) {
               return DataResult.error(() -> "No registry id for recipe");
            } else {
               IIngredientSupplier ingredients = recipeManager.getRecipeIngredients(recipeCategory, (T)recipe);
               List<ITypedIngredient<?>> outputs = ingredients.getIngredients(RecipeIngredientRole.OUTPUT);
               if (!outputs.isEmpty()) {
                  CodecHelper.Data result = new CodecHelper.Data(registryId, outputs.getFirst(), RecipeIngredientRole.OUTPUT);
                  return DataResult.success(result);
               } else {
                  List<ITypedIngredient<?>> inputs = ingredients.getIngredients(RecipeIngredientRole.INPUT);
                  if (!inputs.isEmpty()) {
                     CodecHelper.Data result = new CodecHelper.Data(registryId, inputs.getFirst(), RecipeIngredientRole.INPUT);
                     return DataResult.success(result);
                  } else {
                     return DataResult.error(() -> "No inputs or outputs for recipe");
                  }
               }
            }
         }
      );
   }

   @Override
   public Codec<IRecipeType<?>> getRecipeTypeCodec(IRecipeManager recipeManager) {
      if (this.recipeTypeCodec == null) {
         this.recipeTypeCodec = Identifier.CODEC
            .flatXmap(
               uid -> recipeManager.getRecipeType(uid)
                  .<DataResult>map(DataResult::success)
                  .orElseGet(() -> DataResult.error(() -> "Failed to find recipe type " + uid)),
               recipeType -> {
                  Identifier uid = recipeType.getUid();
                  return DataResult.success(uid);
               }
            );
      }

      return this.recipeTypeCodec;
   }

   private record Data(Identifier registryId, ITypedIngredient<?> ingredient, RecipeIngredientRole ingredientRole) {
   }
}
