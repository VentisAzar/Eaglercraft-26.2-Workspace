package mezz.jei.library.plugins.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientConfigs;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.recipes.TagRecipeUtil;
import mezz.jei.common.util.RegistryUtil;
import mezz.jei.library.plugins.jei.info.IngredientInfoRecipeCategory;
import mezz.jei.library.plugins.jei.tags.ITagInfoRecipe;
import mezz.jei.library.plugins.jei.tags.TagInfoRecipeCategory;
import mezz.jei.library.plugins.jei.tags.TagInfoRecipeMaker;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public class JeiInternalPlugin implements IModPlugin {
   private final List<TagInfoRecipeMaker<?, ?>> tagInfoRecipeMakers = new ArrayList<>();

   @Override
   public Identifier getPluginUid() {
      return Identifier.fromNamespaceAndPath("jei", "internal");
   }

   @Override
   public void registerCategories(IRecipeCategoryRegistration registration) {
      IJeiHelpers jeiHelpers = registration.getJeiHelpers();
      IIngredientManager ingredientManager = jeiHelpers.getIngredientManager();
      Textures textures = Internal.getTextures();
      registration.addRecipeCategories(new IngredientInfoRecipeCategory(textures));
      this.tagInfoRecipeMakers.clear();
      IClientConfigs jeiClientConfigs = Internal.getClientConfigs();
      IClientConfig clientConfig = jeiClientConfigs.getClientConfig();
      if ((Boolean)clientConfig.showTagRecipesEnabled().get()) {
         RegistryUtil.getRegistryAccess().registries().forEach(entry -> {
            Registry<?> registry = entry.value();
            createAndRegisterTagCategory(registration, this.tagInfoRecipeMakers, ingredientManager, registry);
         });
      }
   }

   @Override
   public void registerRecipes(IRecipeRegistration registration) {
      IClientConfigs jeiClientConfigs = Internal.getClientConfigs();
      IClientConfig clientConfig = jeiClientConfigs.getClientConfig();
      if ((Boolean)clientConfig.showTagRecipesEnabled().get()) {
         for (TagInfoRecipeMaker<?, ?> data : this.tagInfoRecipeMakers) {
            data.addRecipes(registration);
         }
      }

      this.tagInfoRecipeMakers.clear();
   }

   private static <B> void createAndRegisterTagCategory(
      IRecipeCategoryRegistration registration, List<TagInfoRecipeMaker<?, ?>> tagInfoRecipeMakers, IIngredientManager ingredientManager, Registry<B> registry
   ) {
      registry.getAny()
         .ifPresent(
            holder -> {
               IJeiHelpers jeiHelpers = registration.getJeiHelpers();
               IGuiHelper guiHelper = jeiHelpers.getGuiHelper();
               B ingredient = (B)holder.value();
               IIngredientType<B> type = ingredientManager.getIngredientTypeChecked(ingredient).orElse(null);
               if (type != null) {
                  Identifier id = registry.key().identifier();
                  IRecipeType<ITagInfoRecipe> recipeType = createTagInfoRecipeType(id);
                  registration.addRecipeCategories(new TagInfoRecipeCategory<>(guiHelper, recipeType, id));
                  tagInfoRecipeMakers.add(new TagInfoRecipeMaker<>(type, recipeType, Function.identity(), registry.key()));
               } else {
                  IIngredientTypeWithSubtypes<B, Object> typeWithSubtypes = ingredientManager.<B, Object>getIngredientTypeWithSubtypesFromBase(ingredient)
                     .orElse(null);
                  if (typeWithSubtypes == null || !createAndRegisterTagCategory(registration, tagInfoRecipeMakers, registry, ingredient, typeWithSubtypes)) {
                     if (ingredient instanceof ItemLike) {
                        Registry<? extends ItemLike> itemLikeRegistry = registry;
                        if (createAndRegisterItemLikeTagCategory(registration, tagInfoRecipeMakers, (Registry<B>)itemLikeRegistry)) {
                           return;
                        }
                     }
                  }
               }
            }
         );
   }

   private static IRecipeType<ITagInfoRecipe> createTagInfoRecipeType(Identifier id) {
      Identifier recipeTypeUid = TagRecipeUtil.getRecipeTypeUid(id);
      return IRecipeType.create(recipeTypeUid, ITagInfoRecipe.class);
   }

   private static <B, I> boolean createAndRegisterTagCategory(
      IRecipeCategoryRegistration registration,
      List<TagInfoRecipeMaker<?, ?>> tagInfoRecipeMakers,
      Registry<B> registry,
      B baseIngredient,
      IIngredientTypeWithSubtypes<B, I> knownType
   ) {
      IJeiHelpers jeiHelpers = registration.getJeiHelpers();
      IGuiHelper guiHelper = jeiHelpers.getGuiHelper();

      try {
         knownType.getDefaultIngredient(baseIngredient);
      } catch (UnsupportedOperationException ignored) {
         return false;
      }

      Identifier id = registry.key().identifier();
      IRecipeType<ITagInfoRecipe> recipeType = createTagInfoRecipeType(id);
      registration.addRecipeCategories(new TagInfoRecipeCategory<>(guiHelper, recipeType, id));
      tagInfoRecipeMakers.add(new TagInfoRecipeMaker<>(knownType, recipeType, knownType::getDefaultIngredient, registry.key()));
      return true;
   }

   private static <B extends ItemLike> boolean createAndRegisterItemLikeTagCategory(
      IRecipeCategoryRegistration registration, List<TagInfoRecipeMaker<?, ?>> tagInfoRecipeMakers, Registry<B> registry
   ) {
      IJeiHelpers jeiHelpers = registration.getJeiHelpers();
      IGuiHelper guiHelper = jeiHelpers.getGuiHelper();
      ResourceKey<? extends Registry<B>> registryKey = registry.key();
      Identifier id = registryKey.identifier();
      IRecipeType<ITagInfoRecipe> recipeType = createTagInfoRecipeType(id);
      registration.addRecipeCategories(new TagInfoRecipeCategory<>(guiHelper, recipeType, id));
      tagInfoRecipeMakers.add(new TagInfoRecipeMaker<>(VanillaTypes.ITEM_STACK, recipeType, i -> i.asItem().getDefaultInstance(), registryKey));
      return true;
   }
}
