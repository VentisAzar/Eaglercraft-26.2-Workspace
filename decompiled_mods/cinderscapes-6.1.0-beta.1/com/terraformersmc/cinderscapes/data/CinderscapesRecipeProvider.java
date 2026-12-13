package com.terraformersmc.cinderscapes.data;

import com.terraformersmc.cinderscapes.init.CinderscapesBlockFamilies;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import com.terraformersmc.cinderscapes.init.CinderscapesItems;
import com.terraformersmc.cinderscapes.tag.CinderscapesBlockItemTags;
import com.terraformersmc.cinderscapes.tag.CinderscapesItemTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CinderscapesRecipeProvider extends FabricRecipeProvider {
   protected CinderscapesRecipeProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
   }

   public RecipeProvider createRecipeProvider(Provider registryLookup, RecipeOutput exporter) {
      return new RecipeProvider(registryLookup, exporter) {
         public void buildRecipes() {
            FeatureFlagSet enabledFeatures = FeatureFlagSet.of(FeatureFlags.VANILLA);
            this.shaped(RecipeCategory.REDSTONE, Items.COMPARATOR, 1)
               .pattern(" T ")
               .pattern("TQT")
               .pattern("SSS")
               .define('T', Items.REDSTONE_TORCH)
               .define('Q', ConventionalItemTags.QUARTZ_GEMS)
               .define('S', Items.STONE)
               .unlockedBy("has_quartz", this.has(ConventionalItemTags.QUARTZ_GEMS))
               .save(this.output);
            this.shaped(RecipeCategory.REDSTONE, Items.DAYLIGHT_DETECTOR, 1)
               .pattern("GGG")
               .pattern("QQQ")
               .pattern("WWW")
               .define('G', Items.GLASS)
               .define('Q', ConventionalItemTags.QUARTZ_GEMS)
               .define('W', ItemTags.WOODEN_SLABS)
               .unlockedBy("has_quartz", this.has(ConventionalItemTags.QUARTZ_GEMS))
               .save(this.output);
            this.shaped(RecipeCategory.REDSTONE, Items.OBSERVER, 1)
               .pattern("CCC")
               .pattern("RRQ")
               .pattern("CCC")
               .define('C', Items.COBBLESTONE)
               .define('Q', ConventionalItemTags.QUARTZ_GEMS)
               .define('R', Items.REDSTONE)
               .unlockedBy("has_quartz", this.has(ConventionalItemTags.QUARTZ_GEMS))
               .save(this.output);
            this.shaped(RecipeCategory.DECORATIONS, CinderscapesBlocks.ASH, 6)
               .pattern("AAA")
               .define('A', CinderscapesBlocks.ASH_BLOCK)
               .unlockedBy("has_ash_blocks", this.has(CinderscapesBlocks.ASH_BLOCK))
               .save(this.output);
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ASH_BLOCK, 1)
               .pattern("aa")
               .pattern("aa")
               .define('a', CinderscapesItems.ASH_PILE)
               .unlockedBy("has_ash_piles", this.has(CinderscapesItems.ASH_PILE))
               .save(this.output);
            this.shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 1)
               .requires(CinderscapesItemTags.SULFURS)
               .requires(ItemTags.COALS)
               .requires(Items.BONE_MEAL)
               .unlockedBy("has_sulfurs", this.has(CinderscapesItemTags.SULFURS))
               .save(this.output);
            this.nineBlockStorageRecipes(RecipeCategory.MISC, CinderscapesItems.SULFUR, RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_BLOCK);
            this.oreBlasting(
               List.of(CinderscapesItems.SULFUR_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SULFUR, 0.1F, 100, "blasting"
            );
            this.oreSmelting(
               List.of(CinderscapesItems.SULFUR_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SULFUR, 0.1F, 200, "smelting"
            );
            this.chiseled(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_SLAB);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
            this.oreSmelting(
               List.of(CinderscapesBlocks.ROSE_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.ROSE_QUARTZ, 0.2F, 200, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_BLOCK, 1)
               .pattern("qq")
               .pattern("qq")
               .define('q', CinderscapesItems.ROSE_QUARTZ)
               .unlockedBy("has_quartz", this.has(CinderscapesItems.ROSE_QUARTZ))
               .save(this.output);
            this.polished(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_BRICKS, CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_BRICKS, CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
            this.oreBlasting(
               List.of(CinderscapesBlocks.ROSE_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.ROSE_QUARTZ, 0.2F, 100, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_PILLAR, 2)
               .pattern("Q")
               .pattern("Q")
               .define('Q', CinderscapesBlocks.ROSE_QUARTZ_BLOCK)
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesBlocks.ROSE_QUARTZ_BLOCK))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_PILLAR, CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  CinderscapesBlocks.ROSE_QUARTZ_SLAB,
                  Ingredient.of(
                     new ItemLike[]{CinderscapesBlocks.CHISELED_ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_PILLAR}
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.ROSE_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_SLAB, CinderscapesBlocks.ROSE_QUARTZ_BLOCK, 2);
            this.stairBuilder(
                  CinderscapesBlocks.ROSE_QUARTZ_STAIRS,
                  Ingredient.of(
                     new ItemLike[]{CinderscapesBlocks.CHISELED_ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_BLOCK, CinderscapesBlocks.ROSE_QUARTZ_PILLAR}
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.ROSE_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.ROSE_QUARTZ_STAIRS, CinderscapesBlocks.ROSE_QUARTZ_BLOCK);
            this.oreSmelting(
               List.of(CinderscapesBlocks.ROSE_QUARTZ_BLOCK),
               RecipeCategory.BUILDING_BLOCKS,
               CookingBookCategory.BLOCKS,
               CinderscapesBlocks.SMOOTH_ROSE_QUARTZ,
               0.1F,
               200,
               "building_blocks"
            );
            this.slab(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ, 2);
            this.stairBuilder(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_STAIRS, Ingredient.of(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ))
               .unlockedBy("has_smooth_quartz", this.has(CinderscapesBlocks.SMOOTH_ROSE_QUARTZ))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ_STAIRS, CinderscapesBlocks.SMOOTH_ROSE_QUARTZ);
            this.chiseled(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_SLAB);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK
            );
            this.oreSmelting(
               List.of(CinderscapesBlocks.SMOKY_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SMOKY_QUARTZ, 0.2F, 200, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK, 1)
               .pattern("qq")
               .pattern("qq")
               .define('q', CinderscapesItems.SMOKY_QUARTZ)
               .unlockedBy("has_quartz", this.has(CinderscapesItems.SMOKY_QUARTZ))
               .save(this.output);
            this.polished(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_BRICKS, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_BRICKS, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK);
            this.oreBlasting(
               List.of(CinderscapesBlocks.SMOKY_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SMOKY_QUARTZ, 0.2F, 100, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_PILLAR, 2)
               .pattern("Q")
               .pattern("Q")
               .define('Q', CinderscapesBlocks.SMOKY_QUARTZ_BLOCK)
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesBlocks.SMOKY_QUARTZ_BLOCK))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_PILLAR, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  CinderscapesBlocks.SMOKY_QUARTZ_SLAB,
                  Ingredient.of(
                     new ItemLike[]{
                        CinderscapesBlocks.CHISELED_SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_PILLAR
                     }
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.SMOKY_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_SLAB, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK, 2);
            this.stairBuilder(
                  CinderscapesBlocks.SMOKY_QUARTZ_STAIRS,
                  Ingredient.of(
                     new ItemLike[]{
                        CinderscapesBlocks.CHISELED_SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK, CinderscapesBlocks.SMOKY_QUARTZ_PILLAR
                     }
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.SMOKY_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOKY_QUARTZ_STAIRS, CinderscapesBlocks.SMOKY_QUARTZ_BLOCK);
            this.oreSmelting(
               List.of(CinderscapesBlocks.SMOKY_QUARTZ_BLOCK),
               RecipeCategory.BUILDING_BLOCKS,
               CookingBookCategory.BLOCKS,
               CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ,
               0.1F,
               200,
               "building_blocks"
            );
            this.slab(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ, 2
            );
            this.stairBuilder(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_STAIRS, Ingredient.of(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ))
               .unlockedBy("has_smooth_quartz", this.has(CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ))
               .save(this.output);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ_STAIRS, CinderscapesBlocks.SMOOTH_SMOKY_QUARTZ
            );
            this.chiseled(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_SLAB);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.CHISELED_SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK
            );
            this.oreSmelting(
               List.of(CinderscapesBlocks.SULFUR_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SULFUR_QUARTZ, 0.2F, 200, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK, 1)
               .pattern("qq")
               .pattern("qq")
               .define('q', CinderscapesItems.SULFUR_QUARTZ)
               .unlockedBy("has_quartz", this.has(CinderscapesItems.SULFUR_QUARTZ))
               .save(this.output);
            this.polished(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_BRICKS, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_BRICKS, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK);
            this.oreBlasting(
               List.of(CinderscapesBlocks.SULFUR_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CinderscapesItems.SULFUR_QUARTZ, 0.2F, 100, "misc"
            );
            this.shaped(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_PILLAR, 2)
               .pattern("Q")
               .pattern("Q")
               .define('Q', CinderscapesBlocks.SULFUR_QUARTZ_BLOCK)
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesBlocks.SULFUR_QUARTZ_BLOCK))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_PILLAR, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  CinderscapesBlocks.SULFUR_QUARTZ_SLAB,
                  Ingredient.of(
                     new ItemLike[]{
                        CinderscapesBlocks.CHISELED_SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_PILLAR
                     }
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.SULFUR_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_SLAB, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK, 2);
            this.stairBuilder(
                  CinderscapesBlocks.SULFUR_QUARTZ_STAIRS,
                  Ingredient.of(
                     new ItemLike[]{
                        CinderscapesBlocks.CHISELED_SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK, CinderscapesBlocks.SULFUR_QUARTZ_PILLAR
                     }
                  )
               )
               .unlockedBy("has_quartz_blocks", this.has(CinderscapesItemTags.SULFUR_QUARTZ_CONVERTIBLES))
               .save(this.output);
            this.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SULFUR_QUARTZ_STAIRS, CinderscapesBlocks.SULFUR_QUARTZ_BLOCK);
            this.oreSmelting(
               List.of(CinderscapesBlocks.SULFUR_QUARTZ_BLOCK),
               RecipeCategory.BUILDING_BLOCKS,
               CookingBookCategory.BLOCKS,
               CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ,
               0.1F,
               200,
               "building_blocks"
            );
            this.slab(RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_SLAB, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ, 2
            );
            this.stairBuilder(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_STAIRS, Ingredient.of(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ))
               .unlockedBy("has_smooth_quartz", this.has(CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ))
               .save(this.output);
            this.stonecutterResultFromBase(
               RecipeCategory.BUILDING_BLOCKS, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ_STAIRS, CinderscapesBlocks.SMOOTH_SULFUR_QUARTZ
            );
            this.generateRecipes(CinderscapesBlockFamilies.SCORCHED, enabledFeatures);
            this.planksFromLogs(CinderscapesBlocks.SCORCHED_PLANKS, CinderscapesBlockItemTags.SCORCHED_STEMS.item(), 4);
            this.woodFromLogs(CinderscapesBlocks.SCORCHED_HYPHAE, CinderscapesBlocks.SCORCHED_STEM);
            this.woodFromLogs(CinderscapesBlocks.STRIPPED_SCORCHED_HYPHAE, CinderscapesBlocks.STRIPPED_SCORCHED_STEM);
            this.shelf(CinderscapesBlocks.SCORCHED_SHELF, CinderscapesItems.STRIPPED_SCORCHED_STEM);
            this.generateRecipes(CinderscapesBlockFamilies.UMBRAL, enabledFeatures);
            this.planksFromLogs(CinderscapesBlocks.UMBRAL_PLANKS, CinderscapesBlockItemTags.UMBRAL_STEMS.item(), 4);
            this.woodFromLogs(CinderscapesBlocks.UMBRAL_HYPHAE, CinderscapesBlocks.UMBRAL_STEM);
            this.woodFromLogs(CinderscapesBlocks.STRIPPED_UMBRAL_HYPHAE, CinderscapesBlocks.STRIPPED_UMBRAL_STEM);
            this.shelf(CinderscapesBlocks.UMBRAL_SHELF, CinderscapesItems.STRIPPED_UMBRAL_STEM);
         }
      };
   }

   public String getName() {
      return "Cinderscapes Recipes";
   }

   protected Identifier getRecipeIdentifier(Identifier identifier) {
      return Identifier.fromNamespaceAndPath("cinderscapes", identifier.getPath());
   }
}
