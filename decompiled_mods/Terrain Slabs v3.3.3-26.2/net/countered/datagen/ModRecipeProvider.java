package net.countered.datagen;

import java.util.concurrent.CompletableFuture;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public class ModRecipeProvider extends FabricRecipeProvider {
   public ModRecipeProvider(FabricPackOutput output, CompletableFuture<Provider> registriesFuture) {
      super(output, registriesFuture);
   }

   protected RecipeProvider createRecipeProvider(Provider registryLookup, final RecipeOutput exporter) {
      return new RecipeProvider(registryLookup, exporter) {
         public void buildRecipes() {
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.DIRT_SLAB.get(), Ingredient.of(Blocks.DIRT))
               .unlockedBy("has_dirt_block", this.has(Blocks.DIRT))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.MUD_SLAB.get(), Ingredient.of(Blocks.MUD))
               .unlockedBy("has_mud_block", this.has(Blocks.MUD))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.FARMLAND_SLAB.get(), Ingredient.of(Blocks.FARMLAND))
               .unlockedBy("has_farmland", this.has(Blocks.FARMLAND))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.COARSE_SLAB.get(), Ingredient.of(Blocks.COARSE_DIRT))
               .unlockedBy("has_coarse_dirt_block", this.has(Blocks.COARSE_DIRT))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.SNOW_SLAB.get(), Ingredient.of(Blocks.SNOW_BLOCK))
               .unlockedBy("has_snow_block", this.has(Blocks.SNOW_BLOCK))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.PACKED_ICE_SLAB.get(), Ingredient.of(Blocks.PACKED_ICE))
               .unlockedBy("has_packed_ice_block", this.has(Blocks.PACKED_ICE))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.DEEPSLATE_SLAB.get(), Ingredient.of(Blocks.DEEPSLATE))
               .unlockedBy("has_deepslate_block", this.has(Blocks.DEEPSLATE))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.CLAY_SLAB.get(), Ingredient.of(Blocks.CLAY))
               .unlockedBy("has_clay_block", this.has(Blocks.CLAY))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.MOSS_SLAB.get(), Ingredient.of(Blocks.MOSS_BLOCK))
               .unlockedBy("has_moss_block", this.has(Blocks.MOSS_BLOCK))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.CALCITE_SLAB.get(), Ingredient.of(Blocks.CALCITE))
               .unlockedBy("has_calcite", this.has(Blocks.CALCITE))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.SMOOTH_BASALT_SLAB.get(), Ingredient.of(Blocks.SMOOTH_BASALT))
               .unlockedBy("has_smooth_basalt", this.has(Blocks.SMOOTH_BASALT))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.LIGHT_BLUE_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.lightBlue())
               )
               .unlockedBy("has_light_blue_terracotta", this.has((ItemLike)Blocks.DYED_TERRACOTTA.lightBlue()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.CYAN_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.cyan())
               )
               .unlockedBy("has_cyan_terracotta", this.has((ItemLike)Blocks.DYED_TERRACOTTA.cyan()))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.ICE_SLAB.get(), Ingredient.of(Blocks.ICE))
               .unlockedBy("has_ice", this.has(Blocks.ICE))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.ROOTED_DIRT_SLAB.get(), Ingredient.of(Blocks.ROOTED_DIRT))
               .unlockedBy("has_rooted_dirt", this.has(Blocks.ROOTED_DIRT))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.PACKED_MUD_SLAB.get(), Ingredient.of(Blocks.PACKED_MUD))
               .unlockedBy("has_packed_mud", this.has(Blocks.PACKED_MUD))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.BLUE_ICE_SLAB.get(), Ingredient.of(Blocks.BLUE_ICE))
               .unlockedBy("has_blue_ice", this.has(Blocks.BLUE_ICE))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.BLACK_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.black())
               )
               .unlockedBy("has_black_terracotta", this.has((ItemLike)Blocks.DYED_TERRACOTTA.black()))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.GRASS_SLAB.get(), Ingredient.of(Blocks.GRASS_BLOCK))
               .unlockedBy("has_grass_block", this.has(Blocks.GRASS_BLOCK))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.MYCELIUM_SLAB.get(), Ingredient.of(Blocks.MYCELIUM))
               .unlockedBy("has_mycelium_block", this.has(Blocks.MYCELIUM))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.PODZOL_SLAB.get(), Ingredient.of(Blocks.PODZOL))
               .unlockedBy("has_podzol_block", this.has(Blocks.PODZOL))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.PATH_SLAB.get(), Ingredient.of(Blocks.DIRT_PATH))
               .unlockedBy("has_dirt_path_block", this.has(Blocks.DIRT_PATH))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.GRAVEL_SLAB.get(), Ingredient.of(Blocks.GRAVEL))
               .unlockedBy("has_gravel_block", this.has(Blocks.GRAVEL))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.SAND_SLAB.get(), Ingredient.of(Blocks.SAND))
               .unlockedBy("has_sand_block", this.has(Blocks.SAND))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.RED_SAND_SLAB.get(), Ingredient.of(Blocks.RED_SAND))
               .unlockedBy("has_red_sand_block", this.has(Blocks.RED_SAND))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.TERRACOTTA_SLAB.get(), Ingredient.of(Blocks.TERRACOTTA))
               .unlockedBy("has_terracotta_block", this.has(Blocks.TERRACOTTA))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.RED_TERRACOTTA_SLAB.get(), Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.red())
               )
               .unlockedBy("has_red_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.red()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.ORANGE_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.orange())
               )
               .unlockedBy("has_orange_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.orange()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.LIGHT_GRAY_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.lightGray())
               )
               .unlockedBy("has_light_gray_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.lightGray()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.WHITE_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.white())
               )
               .unlockedBy("has_white_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.white()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.BROWN_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.brown())
               )
               .unlockedBy("has_brown_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.brown()))
               .save(exporter);
            this.slabBuilder(
                  RecipeCategory.BUILDING_BLOCKS,
                  (ItemLike)ModBlocksRegistry.YELLOW_TERRACOTTA_SLAB.get(),
                  Ingredient.of((ItemLike)Blocks.DYED_TERRACOTTA.yellow())
               )
               .unlockedBy("has_yellow_terracotta_block", this.has((ItemLike)Blocks.DYED_TERRACOTTA.yellow()))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.SOUL_SAND_SLAB.get(), Ingredient.of(Blocks.SOUL_SAND))
               .unlockedBy("has_soul_sand_block", this.has(Blocks.SOUL_SAND))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.SOUL_SOIL_SLAB.get(), Ingredient.of(Blocks.SOUL_SOIL))
               .unlockedBy("has_soul_soil_block", this.has(Blocks.SOUL_SOIL))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.NETHERRACK_SLAB.get(), Ingredient.of(Blocks.NETHERRACK))
               .unlockedBy("has_netherrack_block", this.has(Blocks.NETHERRACK))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get(), Ingredient.of(Blocks.WARPED_NYLIUM))
               .unlockedBy("has_warped_nylium_block", this.has(Blocks.WARPED_NYLIUM))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get(), Ingredient.of(Blocks.CRIMSON_NYLIUM))
               .unlockedBy("has_crimson_nylium_block", this.has(Blocks.CRIMSON_NYLIUM))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.BASALT_SLAB.get(), Ingredient.of(Blocks.BASALT))
               .unlockedBy("has_basalt_block", this.has(Blocks.BASALT))
               .save(exporter);
            this.slabBuilder(RecipeCategory.BUILDING_BLOCKS, (ItemLike)ModBlocksRegistry.ENDSTONE_SLAB.get(), Ingredient.of(Blocks.END_STONE))
               .unlockedBy("has_end_stone_block", this.has(Blocks.END_STONE))
               .save(exporter);
         }
      };
   }

   public String getName() {
      return "Terrain Slabs Recipe Provider";
   }
}
