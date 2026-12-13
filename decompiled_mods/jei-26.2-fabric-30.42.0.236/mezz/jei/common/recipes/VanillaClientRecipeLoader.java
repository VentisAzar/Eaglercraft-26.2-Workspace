package mezz.jei.common.recipes;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.Registry.PendingTags;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class VanillaClientRecipeLoader {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final FileToIdConverter RECIPE_LISTER = FileToIdConverter.registry(Registries.RECIPE);

   private VanillaClientRecipeLoader() {
   }

   public static RecipeMap getVanillaRecipes(RegistryAccess registryAccess) {
      SortedMap<Identifier, Recipe<?>> recipes = new TreeMap<>();

      try {
         CloseableResourceManager resourceManager = createVanillaServerDataResourceManager();

         try {
            RegistryOps<JsonElement> ops = createVanillaServerDataSerializationContext(registryAccess, resourceManager);
            SimpleJsonResourceReloadListener.scanDirectory(resourceManager, RECIPE_LISTER, ops, Recipe.CODEC, recipes);
         } catch (Throwable var6) {
            if (resourceManager != null) {
               try {
                  resourceManager.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (resourceManager != null) {
            resourceManager.close();
         }
      } catch (RuntimeException e) {
         LOGGER.error("Failed to load vanilla recipes from client resources.", e);
         return RecipeMap.EMPTY;
      }

      List<RecipeHolder<?>> recipeHolders = new ArrayList<>(recipes.size());
      recipes.forEach((id, recipe) -> {
         ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, id);
         recipeHolders.add(new RecipeHolder(key, recipe));
      });
      RecipeMap recipeMap = RecipeMap.create(recipeHolders);
      LOGGER.info("Loaded {} vanilla recipes from client resources.", recipeMap.values().size());
      return recipeMap;
   }

   private static CloseableResourceManager createVanillaServerDataResourceManager() {
      return new MultiPackResourceManager(PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource()));
   }

   private static RegistryOps<JsonElement> createVanillaServerDataSerializationContext(RegistryAccess registryAccess, CloseableResourceManager resourceManager) {
      Frozen frozenRegistryAccess = registryAccess.freeze();
      List<PendingTags<?>> pendingTags = TagLoader.loadTagsForExistingRegistries(resourceManager, frozenRegistryAccess);
      List<RegistryLookup<?>> updatedLookups = TagLoader.buildUpdatedLookups(frozenRegistryAccess, pendingTags);
      Provider lookupProvider = Provider.create(updatedLookups.stream());
      return lookupProvider.createSerializationContext(JsonOps.INSTANCE);
   }
}
