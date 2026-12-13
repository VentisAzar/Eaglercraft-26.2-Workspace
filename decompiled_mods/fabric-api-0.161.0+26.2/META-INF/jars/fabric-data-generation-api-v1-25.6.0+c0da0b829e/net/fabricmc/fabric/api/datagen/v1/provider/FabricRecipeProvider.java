package net.fabricmc.fabric.api.datagen.v1.provider;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeProvider.Runner;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.Nullable;

public abstract class FabricRecipeProvider extends Runner {
   protected final FabricPackOutput output;
   private final CompletableFuture<Provider> registriesFuture;

   public FabricRecipeProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
      this.output = output;
      this.registriesFuture = registriesFuture;
   }

   protected abstract RecipeProvider createRecipeProvider(Provider var1, RecipeOutput var2);

   protected RecipeOutput withConditions(final RecipeOutput output, final ResourceCondition... conditions) {
      Preconditions.checkArgument(conditions.length > 0, "Must add at least one condition.");
      return new RecipeOutput() {
         public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder) {
            FabricDataGenHelper.addConditions(recipe, conditions);
            output.accept(key, recipe, advancementHolder);
         }

         public Builder advancement() {
            return output.advancement();
         }

         public void includeRootAdvancement() {
         }

         public Identifier getRecipeIdentifier(Identifier recipeId) {
            return output.getRecipeIdentifier(recipeId);
         }
      };
   }

   public CompletableFuture<?> run(CachedOutput output) {
      return this.registriesFuture
         .thenCompose(
            registries -> {
               final Set<Identifier> generatedRecipes = Sets.newHashSet();
               final List<CompletableFuture<?>> list = new ArrayList<>();
               RecipeProvider recipeProvider = this.createRecipeProvider(
                  registries,
                  new RecipeOutput() {
                     public void accept(ResourceKey<Recipe<?>> recipeKey, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
                        Identifier identifier = recipeKey.identifier();
                        if (!generatedRecipes.add(identifier)) {
                           throw new IllegalStateException("Duplicate recipe " + identifier);
                        }

                        RegistryOps<JsonElement> registryOps = registries.createSerializationContext(JsonOps.INSTANCE);
                        JsonObject recipeJson = ((JsonElement)Recipe.CODEC.encodeStart(registryOps, recipe).getOrThrow(IllegalStateException::new))
                           .getAsJsonObject();
                        ResourceCondition[] conditions = FabricDataGenHelper.consumeConditions(recipe);
                        FabricDataGenHelper.addConditions(recipeJson, conditions);
                        PathProvider recipesPathResolver = FabricRecipeProvider.this.output.createRegistryElementsPathProvider(Registries.RECIPE);
                        PathProvider advancementsPathResolver = FabricRecipeProvider.this.output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
                        list.add(DataProvider.saveStable(output, recipeJson, recipesPathResolver.json(identifier)));
                        if (advancement != null) {
                           JsonObject advancementJson = ((JsonElement)Advancement.CODEC
                                 .encodeStart(registryOps, advancement.value())
                                 .getOrThrow(IllegalStateException::new))
                              .getAsJsonObject();
                           FabricDataGenHelper.addConditions(advancementJson, conditions);
                           list.add(DataProvider.saveStable(output, advancementJson, advancementsPathResolver.json(advancement.id())));
                        }
                     }

                     public Builder advancement() {
                        return Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
                     }

                     public void includeRootAdvancement() {
                     }

                     public Identifier getRecipeIdentifier(Identifier recipeId) {
                        return FabricRecipeProvider.this.getRecipeIdentifier(recipeId);
                     }
                  }
               );
               recipeProvider.buildRecipes();
               return CompletableFuture.allOf(list.toArray(CompletableFuture[]::new));
            }
         );
   }

   protected Identifier getRecipeIdentifier(Identifier identifier) {
      return Identifier.fromNamespaceAndPath(this.output.getModId(), identifier.getPath());
   }
}
