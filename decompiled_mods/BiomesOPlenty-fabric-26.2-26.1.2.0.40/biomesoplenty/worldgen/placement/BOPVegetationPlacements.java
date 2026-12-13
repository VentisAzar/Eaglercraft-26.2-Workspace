package biomesoplenty.worldgen.placement;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.util.worldgen.BOPPlacementUtils;
import biomesoplenty.worldgen.feature.BOPTreeFeatures;
import biomesoplenty.worldgen.feature.BOPVegetationFeatures;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class BOPVegetationPlacements {
   public static final ResourceKey<PlacedFeature> CLOVER_NORMAL = BOPPlacementUtils.createKey("patch_clover_normal");
   public static final ResourceKey<PlacedFeature> CLOVER_EXTRA = BOPPlacementUtils.createKey("patch_clover_extra");
   public static final ResourceKey<PlacedFeature> COLD_DESERT_ROCKS = BOPPlacementUtils.createKey("cold_desert_rocks");
   public static final ResourceKey<PlacedFeature> PRISMARINE_SPIKE = BOPPlacementUtils.createKey("prismarine_spike");
   public static final ResourceKey<PlacedFeature> HIGHLAND_ROCKS = BOPPlacementUtils.createKey("highland_rocks");
   public static final ResourceKey<PlacedFeature> HUGE_TOADSTOOL = BOPPlacementUtils.createKey("huge_toadstool");
   public static final ResourceKey<PlacedFeature> HUGE_CLOVER = BOPPlacementUtils.createKey("huge_clover");
   public static final ResourceKey<PlacedFeature> HUGE_FLOWER = BOPPlacementUtils.createKey("huge_flower");
   public static final ResourceKey<PlacedFeature> HUGE_LILY_PAD = BOPPlacementUtils.createKey("huge_lily_pad");
   public static final ResourceKey<PlacedFeature> HUGE_RED_MUSHROOM_EXTRA = BOPPlacementUtils.createKey("huge_red_mushroom_extra");
   public static final ResourceKey<PlacedFeature> PATCH_BARLEY = BOPPlacementUtils.createKey("patch_barley");
   public static final ResourceKey<PlacedFeature> PATCH_BARLEY_SPARSE = BOPPlacementUtils.createKey("patch_barley_sparse");
   public static final ResourceKey<PlacedFeature> PATCH_BLUE_HYDRANGEA = BOPPlacementUtils.createKey("patch_blue_hydrangea");
   public static final ResourceKey<PlacedFeature> PATCH_BLUE_HYDRANGEA_EXTRA = BOPPlacementUtils.createKey("patch_blue_hydrangea_extra");
   public static final ResourceKey<PlacedFeature> PATCH_BUSH_1 = BOPPlacementUtils.createKey("patch_bush_1");
   public static final ResourceKey<PlacedFeature> PATCH_BUSH_4 = BOPPlacementUtils.createKey("patch_bush_4");
   public static final ResourceKey<PlacedFeature> PATCH_BOG_BERRY_BUSH = BOPPlacementUtils.createKey("patch_bog_berry_bush");
   public static final ResourceKey<PlacedFeature> PATCH_CATTAIL_NORMAL = BOPPlacementUtils.createKey("patch_cattail_normal");
   public static final ResourceKey<PlacedFeature> PATCH_CATTAIL_EXTRA = BOPPlacementUtils.createKey("patch_cattail_extra");
   public static final ResourceKey<PlacedFeature> PATCH_DEAD_BUSH_4 = BOPPlacementUtils.createKey("patch_dead_bush_4");
   public static final ResourceKey<PlacedFeature> PATCH_DEAD_GRASS = BOPPlacementUtils.createKey("patch_dead_grass");
   public static final ResourceKey<PlacedFeature> PATCH_DESERT_GRASS = BOPPlacementUtils.createKey("patch_desert_grass");
   public static final ResourceKey<PlacedFeature> PATCH_DRY_GRASS_EXTRA = BOPPlacementUtils.createKey("patch_dry_grass_extra");
   public static final ResourceKey<PlacedFeature> PATCH_DUNE_GRASS = BOPPlacementUtils.createKey("patch_dune_grass");
   public static final ResourceKey<PlacedFeature> PATCH_FERN_2 = BOPPlacementUtils.createKey("patch_fern_2");
   public static final ResourceKey<PlacedFeature> PATCH_FERN_4 = BOPPlacementUtils.createKey("patch_fern_4");
   public static final ResourceKey<PlacedFeature> PATCH_FERN_8 = BOPPlacementUtils.createKey("patch_fern_8");
   public static final ResourceKey<PlacedFeature> PATCH_FLOWER_BUDS = BOPPlacementUtils.createKey("patch_flower_buds");
   public static final ResourceKey<PlacedFeature> PATCH_FLOWER_BUDS_EXTRA = BOPPlacementUtils.createKey("patch_flower_buds_extra");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_1 = BOPPlacementUtils.createKey("patch_grass_1");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_3 = BOPPlacementUtils.createKey("patch_grass_3");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_6 = BOPPlacementUtils.createKey("patch_grass_6");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_12 = BOPPlacementUtils.createKey("patch_grass_12");
   public static final ResourceKey<PlacedFeature> PATCH_GRASS_24 = BOPPlacementUtils.createKey("patch_grass_24");
   public static final ResourceKey<PlacedFeature> PATCH_ICY_IRIS = BOPPlacementUtils.createKey("patch_icy_iris");
   public static final ResourceKey<PlacedFeature> PATCH_PITCHER_PLANT = BOPPlacementUtils.createKey("patch_pitcher_plant");
   public static final ResourceKey<PlacedFeature> PATCH_LARGE_FERN_NORMAL = BOPPlacementUtils.createKey("patch_large_fern_normal");
   public static final ResourceKey<PlacedFeature> PATCH_LARGE_FERN_EXTRA = BOPPlacementUtils.createKey("patch_large_fern_extra");
   public static final ResourceKey<PlacedFeature> PATCH_SEA_OATS = BOPPlacementUtils.createKey("patch_sea_oats");
   public static final ResourceKey<PlacedFeature> PATCH_SPROUTS_1 = BOPPlacementUtils.createKey("patch_sprouts_1");
   public static final ResourceKey<PlacedFeature> PATCH_SPROUTS_5 = BOPPlacementUtils.createKey("patch_sprouts_5");
   public static final ResourceKey<PlacedFeature> PATCH_SPROUTS_10 = BOPPlacementUtils.createKey("patch_sprouts_10");
   public static final ResourceKey<PlacedFeature> PATCH_SPROUTS_15 = BOPPlacementUtils.createKey("patch_sprouts_15");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_6 = BOPPlacementUtils.createKey("patch_tall_grass_6");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_12 = BOPPlacementUtils.createKey("patch_tall_grass_12");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_24 = BOPPlacementUtils.createKey("patch_tall_grass_24");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_64 = BOPPlacementUtils.createKey("patch_tall_grass_64");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_GRASS_128 = BOPPlacementUtils.createKey("patch_tall_grass_128");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_LAVENDER = BOPPlacementUtils.createKey("patch_tall_lavender");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_LAVENDER_FOREST = BOPPlacementUtils.createKey("patch_tall_lavender_forest");
   public static final ResourceKey<PlacedFeature> PATCH_TALL_WHITE_LAVENDER = BOPPlacementUtils.createKey("patch_tall_white_lavender");
   public static final ResourceKey<PlacedFeature> PATCH_TINY_CACTUS = BOPPlacementUtils.createKey("patch_tiny_cactus");
   public static final ResourceKey<PlacedFeature> PATCH_TUNDRA_SHRUBS = BOPPlacementUtils.createKey("patch_tundra_shrubs");
   public static final ResourceKey<PlacedFeature> RAINFOREST_CLIFFS_VINES = BOPPlacementUtils.createKey("rainforest_cliffs_vines");
   public static final ResourceKey<PlacedFeature> SMALL_BROWN_MUSHROOM = BOPPlacementUtils.createKey("small_brown_mushroom");
   public static final ResourceKey<PlacedFeature> SMALL_TOADSTOOL = BOPPlacementUtils.createKey("small_toadstool");
   public static final ResourceKey<PlacedFeature> SMALL_RED_MUSHROOM = BOPPlacementUtils.createKey("small_red_mushroom");
   public static final ResourceKey<PlacedFeature> WASTELAND_GRASS_1 = BOPPlacementUtils.createKey("wasteland_grass_1");
   public static final ResourceKey<PlacedFeature> WASTELAND_GRASS_2 = BOPPlacementUtils.createKey("wasteland_grass_2");
   public static final ResourceKey<PlacedFeature> DRIPSTONE_SPLATTER = BOPPlacementUtils.createKey("dripstone_splatter");
   public static final ResourceKey<PlacedFeature> MYCELIUM_SPLATTER = BOPPlacementUtils.createKey("mycelium_splatter");
   public static final ResourceKey<PlacedFeature> TOADSTOOL_NORMAL = BOPPlacementUtils.createKey("toadstool_normal");
   public static final ResourceKey<PlacedFeature> TOADSTOOL_EXTRA = BOPPlacementUtils.createKey("toadstool_extra");
   public static final ResourceKey<PlacedFeature> LILY_PAD_5 = BOPPlacementUtils.createKey("patch_lily_pad_5");
   public static final ResourceKey<PlacedFeature> LILY_PAD_10 = BOPPlacementUtils.createKey("patch_lily_pad_10");
   public static final ResourceKey<PlacedFeature> LILY_PAD_15 = BOPPlacementUtils.createKey("patch_lily_pad_15");
   public static final ResourceKey<PlacedFeature> WATERLILY_FLOWERS = BOPPlacementUtils.createKey("patch_waterlily_flowers");
   public static final ResourceKey<PlacedFeature> PATCH_REED_5 = BOPPlacementUtils.createKey("patch_reed_5");
   public static final ResourceKey<PlacedFeature> PATCH_REED_10 = BOPPlacementUtils.createKey("patch_reed_10");
   public static final ResourceKey<PlacedFeature> PATCH_REED_50 = BOPPlacementUtils.createKey("patch_reed_50");
   public static final ResourceKey<PlacedFeature> PATCH_WATERGRASS_10 = BOPPlacementUtils.createKey("patch_watergrass_10");
   public static final ResourceKey<PlacedFeature> PATCH_WATERGRASS_50 = BOPPlacementUtils.createKey("patch_watergrass_50");
   public static final ResourceKey<PlacedFeature> PATCH_WATERGRASS_250 = BOPPlacementUtils.createKey("patch_watergrass_250");
   public static final ResourceKey<PlacedFeature> FLOWER_LAVENDER = BOPPlacementUtils.createKey("flower_lavender");
   public static final ResourceKey<PlacedFeature> FLOWER_LUSH_DESERT = BOPPlacementUtils.createKey("flower_lush_desert");
   public static final ResourceKey<PlacedFeature> FLOWER_CONIFEROUS_FOREST = BOPPlacementUtils.createKey("flower_coniferous_forest");
   public static final ResourceKey<PlacedFeature> FLOWER_DEFAULT_EXTENDED_6 = BOPPlacementUtils.createKey("flower_default_extended_6");
   public static final ResourceKey<PlacedFeature> FLOWER_DEFAULT_EXTENDED_15 = BOPPlacementUtils.createKey("flower_default_extended_15");
   public static final ResourceKey<PlacedFeature> FLOWER_FIELD = BOPPlacementUtils.createKey("flower_field");
   public static final ResourceKey<PlacedFeature> FLOWER_OVERGROWN_GREENS = BOPPlacementUtils.createKey("flower_overgrown_greens");
   public static final ResourceKey<PlacedFeature> FLOWER_MOOR = BOPPlacementUtils.createKey("flower_moor");
   public static final ResourceKey<PlacedFeature> FLOWER_MYSTIC_GROVE = BOPPlacementUtils.createKey("flower_mystic_grove");
   public static final ResourceKey<PlacedFeature> FLOWER_OMINOUS_WOODS = BOPPlacementUtils.createKey("flower_ominous_woods");
   public static final ResourceKey<PlacedFeature> FLOWER_ORIGIN_VALLEY = BOPPlacementUtils.createKey("flower_origin_valley");
   public static final ResourceKey<PlacedFeature> FLOWER_POPPY = BOPPlacementUtils.createKey("flower_poppy");
   public static final ResourceKey<PlacedFeature> FLOWER_PUMPKIN_PATCH = BOPPlacementUtils.createKey("flower_pumpkin_patch");
   public static final ResourceKey<PlacedFeature> FLOWER_RAINFOREST = BOPPlacementUtils.createKey("flower_rainforest");
   public static final ResourceKey<PlacedFeature> FLOWER_SCRUBLAND = BOPPlacementUtils.createKey("flower_scrubland");
   public static final ResourceKey<PlacedFeature> FLOWER_SEASONAL_FOREST = BOPPlacementUtils.createKey("flower_seasonal_forest");
   public static final ResourceKey<PlacedFeature> FLOWER_SHRUBLAND = BOPPlacementUtils.createKey("flower_shrubland");
   public static final ResourceKey<PlacedFeature> FLOWER_SNOWBLOSSOM_GROVE = BOPPlacementUtils.createKey("flower_snowblossom_grove");
   public static final ResourceKey<PlacedFeature> FLOWER_SNOWY = BOPPlacementUtils.createKey("flower_snowy");
   public static final ResourceKey<PlacedFeature> FLOWER_SUBTROPICS = BOPPlacementUtils.createKey("flower_subtropics");
   public static final ResourceKey<PlacedFeature> FLOWER_TROPICS = BOPPlacementUtils.createKey("flower_tropics");
   public static final ResourceKey<PlacedFeature> FLOWER_VIOLET = BOPPlacementUtils.createKey("flower_violet");
   public static final ResourceKey<PlacedFeature> FLOWER_WASTELAND = BOPPlacementUtils.createKey("flower_wasteland");
   public static final ResourceKey<PlacedFeature> FLOWER_WETLAND = BOPPlacementUtils.createKey("flower_wetland");
   public static final ResourceKey<PlacedFeature> FLOWER_PURPLE_WILDFLOWERS = BOPPlacementUtils.createKey("flower_purple_wildflowers");
   public static final ResourceKey<PlacedFeature> GOLDENROD = BOPPlacementUtils.createKey("goldenrod");
   public static final ResourceKey<PlacedFeature> LILAC_NORMAL = BOPPlacementUtils.createKey("patch_lilac_normal");
   public static final ResourceKey<PlacedFeature> LILAC_EXTRA = BOPPlacementUtils.createKey("patch_lilac_extra");
   public static final ResourceKey<PlacedFeature> ORIGIN_DANDELION_BONEMEAL = BOPPlacementUtils.createKey("origin_dandelion_bonemeal");
   public static final ResourceKey<PlacedFeature> ORIGIN_ROSE_BONEMEAL = BOPPlacementUtils.createKey("origin_rose_bonemeal");
   public static final ResourceKey<PlacedFeature> PEONY = BOPPlacementUtils.createKey("patch_peony");
   public static final ResourceKey<PlacedFeature> ROSE_BUSH_NORMAL = BOPPlacementUtils.createKey("rose_bush_normal");
   public static final ResourceKey<PlacedFeature> ROSE_BUSH_EXTRA = BOPPlacementUtils.createKey("rose_bush_extra");
   public static final ResourceKey<PlacedFeature> SPROUT_BONEMEAL = BOPPlacementUtils.createKey("sprout_bonemeal");
   public static final ResourceKey<PlacedFeature> SUNFLOWER = BOPPlacementUtils.createKey("sunflower");
   public static final ResourceKey<PlacedFeature> TREES_AURORAL_GARDEN = BOPPlacementUtils.createKey("trees_auroral_garden");
   public static final ResourceKey<PlacedFeature> TREES_BAYOU = BOPPlacementUtils.createKey("trees_bayou");
   public static final ResourceKey<PlacedFeature> TREES_BOG = BOPPlacementUtils.createKey("trees_bog");
   public static final ResourceKey<PlacedFeature> TREES_CONIFEROUS_FOREST = BOPPlacementUtils.createKey("trees_coniferous_forest");
   public static final ResourceKey<PlacedFeature> TREES_DEAD_FOREST = BOPPlacementUtils.createKey("trees_dead_forest");
   public static final ResourceKey<PlacedFeature> TREES_DENSE_WOODLAND = BOPPlacementUtils.createKey("trees_dense_woodland");
   public static final ResourceKey<PlacedFeature> TREES_DRYLAND = BOPPlacementUtils.createKey("trees_dryland");
   public static final ResourceKey<PlacedFeature> TREES_FIELD = BOPPlacementUtils.createKey("trees_field");
   public static final ResourceKey<PlacedFeature> TREES_FIELD_FOREST = BOPPlacementUtils.createKey("trees_field_forest");
   public static final ResourceKey<PlacedFeature> TREES_FUNGAL_JUNGLE = BOPPlacementUtils.createKey("trees_fungal_jungle");
   public static final ResourceKey<PlacedFeature> TREES_FIR_CLEARING = BOPPlacementUtils.createKey("trees_fir_clearing");
   public static final ResourceKey<PlacedFeature> TREES_JADE_CLIFFS = BOPPlacementUtils.createKey("trees_jade_cliffs");
   public static final ResourceKey<PlacedFeature> TREES_HOT_SPRINGS = BOPPlacementUtils.createKey("trees_hot_springs");
   public static final ResourceKey<PlacedFeature> TREES_LAVENDER_FIELD = BOPPlacementUtils.createKey("trees_lavender_field");
   public static final ResourceKey<PlacedFeature> TREES_LUSH_DESERT = BOPPlacementUtils.createKey("trees_lush_desert");
   public static final ResourceKey<PlacedFeature> TREES_MAPLE_FOREST = BOPPlacementUtils.createKey("trees_maple_forest");
   public static final ResourceKey<PlacedFeature> TREES_MEDITERRANEAN_FOREST = BOPPlacementUtils.createKey("trees_mediterranean_forest");
   public static final ResourceKey<PlacedFeature> TREES_MUSKEG = BOPPlacementUtils.createKey("trees_muskeg");
   public static final ResourceKey<PlacedFeature> TREES_OLD_GROWTH_DEAD_FOREST = BOPPlacementUtils.createKey("trees_old_growth_dead_forest");
   public static final ResourceKey<PlacedFeature> TREES_MYSTIC_GROVE = BOPPlacementUtils.createKey("trees_mystic_grove");
   public static final ResourceKey<PlacedFeature> TREES_OMINOUS_WOODS = BOPPlacementUtils.createKey("trees_ominous_woods");
   public static final ResourceKey<PlacedFeature> TREES_ORCHARD = BOPPlacementUtils.createKey("trees_orchard");
   public static final ResourceKey<PlacedFeature> TREES_ORIGIN_VALLEY = BOPPlacementUtils.createKey("trees_origin_valley");
   public static final ResourceKey<PlacedFeature> TREES_PRAIRIE = BOPPlacementUtils.createKey("trees_prairie");
   public static final ResourceKey<PlacedFeature> TREES_SCRUBLAND = BOPPlacementUtils.createKey("trees_scrubland");
   public static final ResourceKey<PlacedFeature> TREES_WASTELAND = BOPPlacementUtils.createKey("trees_wasteland");
   public static final ResourceKey<PlacedFeature> TREES_WETLAND = BOPPlacementUtils.createKey("trees_wetland");
   public static final ResourceKey<PlacedFeature> TREES_WOODLAND = BOPPlacementUtils.createKey("trees_woodland");
   public static final ResourceKey<PlacedFeature> TREES_RAINFOREST = BOPPlacementUtils.createKey("trees_rainforest");
   public static final ResourceKey<PlacedFeature> TREES_RAINFOREST_CLIFFS = BOPPlacementUtils.createKey("trees_rainforest_cliffs");
   public static final ResourceKey<PlacedFeature> TREES_RAINFOREST_FLOODPLAIN = BOPPlacementUtils.createKey("trees_rainforest_floodplain");
   public static final ResourceKey<PlacedFeature> TREES_REDWOOD_FOREST = BOPPlacementUtils.createKey("trees_redwood_forest");
   public static final ResourceKey<PlacedFeature> TREES_ROCKY_SHRUBLAND = BOPPlacementUtils.createKey("trees_rocky_shrubland");
   public static final ResourceKey<PlacedFeature> TREES_SHRUBLAND = BOPPlacementUtils.createKey("trees_shrubland");
   public static final ResourceKey<PlacedFeature> TREES_SEASONAL_FOREST = BOPPlacementUtils.createKey("trees_seasonal_forest");
   public static final ResourceKey<PlacedFeature> TREES_SEASONAL_PUMPKIN_PATCH = BOPPlacementUtils.createKey("trees_seasonal_pumpkin_patch");
   public static final ResourceKey<PlacedFeature> TREES_SNOWBLOSSOM_GROVE = BOPPlacementUtils.createKey("trees_snowblossom_grove");
   public static final ResourceKey<PlacedFeature> TREES_SNOWY_CONIFEROUS_FOREST = BOPPlacementUtils.createKey("trees_snowy_coniferous_forest");
   public static final ResourceKey<PlacedFeature> TREES_SNOWY_MAPLE_FOREST = BOPPlacementUtils.createKey("trees_snowy_maple_forest");
   public static final ResourceKey<PlacedFeature> TREES_SUBTROPICS = BOPPlacementUtils.createKey("trees_subtropics");
   public static final ResourceKey<PlacedFeature> TREES_TROPICS = BOPPlacementUtils.createKey("trees_tropics");
   public static final ResourceKey<PlacedFeature> TREES_TUNDRA = BOPPlacementUtils.createKey("trees_tundra");
   public static final ResourceKey<PlacedFeature> TREES_VOLCANIC_PLAINS = BOPPlacementUtils.createKey("trees_volcanic_plains");
   public static final ResourceKey<PlacedFeature> HIGH_GRASS = BOPPlacementUtils.createKey("high_grass");
   public static final ResourceKey<PlacedFeature> BIG_DRIPLEAF = BOPPlacementUtils.createKey("big_dripleaf");
   public static final ResourceKey<PlacedFeature> BIG_PUMPKIN = BOPPlacementUtils.createKey("big_pumpkin");
   public static final ResourceKey<PlacedFeature> BRAMBLE = BOPPlacementUtils.createKey("bramble");
   public static final ResourceKey<PlacedFeature> HOT_SPRING_VENTS = BOPPlacementUtils.createKey("hot_spring_vents");
   public static final ResourceKey<PlacedFeature> MOSS_SPLATTER = BOPPlacementUtils.createKey("moss_splatter");
   public static final ResourceKey<PlacedFeature> PUMPKIN_PATCH = BOPPlacementUtils.createKey("pumpkin_patch");
   public static final ResourceKey<PlacedFeature> RED_MAPLE_LEAF_LITTER = BOPPlacementUtils.createKey("red_maple_leaf_litter");
   public static final ResourceKey<PlacedFeature> ORANGE_MAPLE_LEAF_LITTER = BOPPlacementUtils.createKey("orange_maple_leaf_litter");
   public static final ResourceKey<PlacedFeature> YELLOW_MAPLE_LEAF_LITTER = BOPPlacementUtils.createKey("yellow_maple_leaf_litter");
   public static final ResourceKey<PlacedFeature> SPARSE_DUNE_GRASS = BOPPlacementUtils.createKey("sparse_dune_grass");
   public static final ResourceKey<PlacedFeature> ROOTED_STUMP = BOPPlacementUtils.createKey("rooted_stump");
   public static final ResourceKey<PlacedFeature> SCATTERED_ROCKS = BOPPlacementUtils.createKey("scattered_rocks");
   public static final ResourceKey<PlacedFeature> SCATTERED_ROCKS_HIGHLAND = BOPPlacementUtils.createKey("scattered_rocks_highland");
   public static final ResourceKey<PlacedFeature> SCRUB_EXTRA = BOPPlacementUtils.createKey("scrub_extra");
   public static final ResourceKey<PlacedFeature> SCRUB_NORMAL = BOPPlacementUtils.createKey("scrub_normal");
   public static final ResourceKey<PlacedFeature> SHORT_BAMBOO = BOPPlacementUtils.createKey("short_bamboo");
   public static final ResourceKey<PlacedFeature> TERMITE_MOUND = BOPPlacementUtils.createKey("termite_mound");
   public static final ResourceKey<PlacedFeature> THIN_BAMBOO = BOPPlacementUtils.createKey("thin_bamboo");
   public static final ResourceKey<PlacedFeature> SMALL_DRIPLEAF = BOPPlacementUtils.createKey("small_dripleaf");
   public static final ResourceKey<PlacedFeature> FALLEN_LOG = BOPPlacementUtils.createKey("fallen_log");
   public static final ResourceKey<PlacedFeature> FALLEN_FIR_LOG = BOPPlacementUtils.createKey("fallen_fir_log");
   public static final ResourceKey<PlacedFeature> FALLEN_BIRCH_LOG = BOPPlacementUtils.createKey("fallen_birch_log");
   public static final ResourceKey<PlacedFeature> FALLEN_DEAD_LOG = BOPPlacementUtils.createKey("fallen_dead_log");
   public static final ResourceKey<PlacedFeature> FALLEN_JACARANDA_LOG = BOPPlacementUtils.createKey("fallen_jacaranda_log");

   public static void bootstrap(BootstrapContext<PlacedFeature> context) {
      HolderGetter<ConfiguredFeature<?, ?>> configuredFeatureGetter = context.lookup(Registries.CONFIGURED_FEATURE);
      Holder<ConfiguredFeature<?, ?>> PATCH_CLOVER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_CLOVER);
      Holder<ConfiguredFeature<?, ?>> HUGE_TOADSTOOL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HUGE_TOADSTOOL);
      Holder<ConfiguredFeature<?, ?>> HUGE_CLOVER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HUGE_CLOVER);
      Holder<ConfiguredFeature<?, ?>> HUGE_FLOWER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HUGE_FLOWER);
      Holder<ConfiguredFeature<?, ?>> HUGE_LILY_PAD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HUGE_LILY_PAD);
      Holder<ConfiguredFeature<?, ?>> PATCH_BARLEY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_BARLEY);
      Holder<ConfiguredFeature<?, ?>> HUGE_RED_MUSHROOM = configuredFeatureGetter.getOrThrow(TreeFeatures.HUGE_RED_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> PATCH_BLUE_HYDRANGEA = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_BLUE_HYDRANGEA);
      Holder<ConfiguredFeature<?, ?>> PATCH_BUSH = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_BUSH);
      Holder<ConfiguredFeature<?, ?>> PATCH_BERRY_BUSH = configuredFeatureGetter.getOrThrow(VegetationFeatures.BERRY_BUSH);
      Holder<ConfiguredFeature<?, ?>> PATCH_CATTAIL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_CATTAIL);
      Holder<ConfiguredFeature<?, ?>> PATCH_DEAD_BUSH = configuredFeatureGetter.getOrThrow(VegetationFeatures.DEAD_BUSH);
      Holder<ConfiguredFeature<?, ?>> PATCH_DEAD_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_DEAD_GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_DESERT_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_DESERT_GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_DRY_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_DRY_GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_DUNE_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_DUNE_GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_FERN = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_FERN);
      Holder<ConfiguredFeature<?, ?>> PATCH_FLOWER_BUDS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_FLOWER_BUDS);
      Holder<ConfiguredFeature<?, ?>> PATCH_GRASS = configuredFeatureGetter.getOrThrow(VegetationFeatures.GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_ICY_IRIS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_ICY_IRIS);
      Holder<ConfiguredFeature<?, ?>> PATCH_PITCHER_PLANT = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_PITCHER_PLANT);
      Holder<ConfiguredFeature<?, ?>> PATCH_LARGE_FERN = configuredFeatureGetter.getOrThrow(VegetationFeatures.LARGE_FERN);
      Holder<ConfiguredFeature<?, ?>> PATCH_SEA_OATS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_SEA_OATS);
      Holder<ConfiguredFeature<?, ?>> PATCH_SPROUTS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_SPROUTS);
      Holder<ConfiguredFeature<?, ?>> PATCH_TALL_GRASS = configuredFeatureGetter.getOrThrow(VegetationFeatures.TALL_GRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_TALL_LAVENDER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_TALL_LAVENDER);
      Holder<ConfiguredFeature<?, ?>> PATCH_TALL_WHITE_LAVENDER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_TALL_WHITE_LAVENDER);
      Holder<ConfiguredFeature<?, ?>> PATCH_TINY_CACTUS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_TINY_CACTUS);
      Holder<ConfiguredFeature<?, ?>> PATCH_TUNDRA_SHRUBS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_TUNDRA_SHRUBS);
      Holder<ConfiguredFeature<?, ?>> RAINFOREST_CLIFFS_VINES = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.RAINFOREST_CLIFFS_VINES);
      Holder<ConfiguredFeature<?, ?>> SMALL_BROWN_MUSHROOM = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SMALL_BROWN_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> SMALL_TOADSTOOL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SMALL_TOADSTOOL);
      Holder<ConfiguredFeature<?, ?>> SMALL_RED_MUSHROOM = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SMALL_RED_MUSHROOM);
      Holder<ConfiguredFeature<?, ?>> WASTELAND_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.WASTELAND_GRASS);
      Holder<ConfiguredFeature<?, ?>> DRIPSTONE_SPLATTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.DRIPSTONE_SPLATTER);
      Holder<ConfiguredFeature<?, ?>> MYCELIUM_SPLATTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.MYCELIUM_SPLATTER);
      Holder<ConfiguredFeature<?, ?>> TOADSTOOL_NORMAL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TOADSTOOL_NORMAL);
      Holder<ConfiguredFeature<?, ?>> PATCH_WATERLILY = configuredFeatureGetter.getOrThrow(VegetationFeatures.WATERLILY);
      Holder<ConfiguredFeature<?, ?>> PATCH_REED = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_REED);
      Holder<ConfiguredFeature<?, ?>> PATCH_WATERGRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_WATERGRASS);
      Holder<ConfiguredFeature<?, ?>> PATCH_WATERLILY_FLOWER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_WATERLILY_FLOWER);
      Holder<ConfiguredFeature<?, ?>> FLOWER_LAVENDER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_LAVENDER);
      Holder<ConfiguredFeature<?, ?>> FLOWER_PURPLE_WILDFLOWERS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_PURPLE_WILDFLOWERS);
      Holder<ConfiguredFeature<?, ?>> FLOWER_CONIFEROUS_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_CONIFEROUS_FOREST);
      Holder<ConfiguredFeature<?, ?>> FLOWER_DEFAULT_EXTENDED = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_DEFAULT_EXTENDED);
      Holder<ConfiguredFeature<?, ?>> FLOWER_FIELD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_FIELD);
      Holder<ConfiguredFeature<?, ?>> FLOWER_OVERGROWN_GREENS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_OVERGROWN_GREENS);
      Holder<ConfiguredFeature<?, ?>> FLOWER_MOOR = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_MOOR);
      Holder<ConfiguredFeature<?, ?>> FLOWER_MYSTIC_GROVE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_MYSTIC_GROVE);
      Holder<ConfiguredFeature<?, ?>> FLOWER_OMINOUS_WOODS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_OMINOUS_WOODS);
      Holder<ConfiguredFeature<?, ?>> FLOWER_ORIGIN_VALLEY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_ORIGIN_VALLEY);
      Holder<ConfiguredFeature<?, ?>> FLOWER_POPPY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_POPPY);
      Holder<ConfiguredFeature<?, ?>> FLOWER_RAINFOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_RAINFOREST);
      Holder<ConfiguredFeature<?, ?>> FLOWER_SEASONAL_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_SEASONAL_FOREST);
      Holder<ConfiguredFeature<?, ?>> FLOWER_SHRUBLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_SHRUBLAND);
      Holder<ConfiguredFeature<?, ?>> FLOWER_SNOWBLOSSOM_GROVE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_SNOWBLOSSOM_GROVE);
      Holder<ConfiguredFeature<?, ?>> FLOWER_SNOWY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_SNOWY);
      Holder<ConfiguredFeature<?, ?>> FLOWER_SUBTROPICS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_SUBTROPICS);
      Holder<ConfiguredFeature<?, ?>> FLOWER_TROPICS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_TROPICS);
      Holder<ConfiguredFeature<?, ?>> FLOWER_VIOLET = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_VIOLET);
      Holder<ConfiguredFeature<?, ?>> FLOWER_WASTELAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_WASTELAND);
      Holder<ConfiguredFeature<?, ?>> FLOWER_WETLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FLOWER_WETLAND);
      Holder<ConfiguredFeature<?, ?>> GOLDENROD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.GOLDENROD);
      Holder<ConfiguredFeature<?, ?>> ORIGIN_DANDELION_BONEMEAL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.ORIGIN_DANDELION_BONEMEAL);
      Holder<ConfiguredFeature<?, ?>> ORIGIN_ROSE_BONEMEAL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.ORIGIN_ROSE_BONEMEAL);
      Holder<ConfiguredFeature<?, ?>> PATCH_LILAC = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_LILAC);
      Holder<ConfiguredFeature<?, ?>> PATCH_PEONY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PATCH_PEONY);
      Holder<ConfiguredFeature<?, ?>> ROSE_BUSH = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.ROSE_BUSH);
      Holder<ConfiguredFeature<?, ?>> SPROUT_BONEMEAL = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SPROUT_BONEMEAL);
      Holder<ConfiguredFeature<?, ?>> SUNFLOWER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SUNFLOWER);
      Holder<ConfiguredFeature<?, ?>> TREES_AURORAL_GARDEN = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_AURORAL_GARDEN);
      Holder<ConfiguredFeature<?, ?>> TREES_BAYOU = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_BAYOU);
      Holder<ConfiguredFeature<?, ?>> TREES_BOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_BOG);
      Holder<ConfiguredFeature<?, ?>> TREES_CONIFEROUS_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_CONIFEROUS_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_DEAD_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_DEAD_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_DENSE_WOODLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_DENSE_WOODLAND);
      Holder<ConfiguredFeature<?, ?>> TREES_DRYLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_DRYLAND);
      Holder<ConfiguredFeature<?, ?>> TREES_FIELD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_FIELD);
      Holder<ConfiguredFeature<?, ?>> TREES_FIELD_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_FIELD_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_FUNGAL_JUNGLE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_FUNGAL_JUNGLE);
      Holder<ConfiguredFeature<?, ?>> FIR_TREE_SMALL = configuredFeatureGetter.getOrThrow(BOPTreeFeatures.FIR_TREE_SMALL);
      Holder<ConfiguredFeature<?, ?>> TREES_HOT_SPRINGS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_HOT_SPRINGS);
      Holder<ConfiguredFeature<?, ?>> TREES_JADE_CLIFFS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_JADE_CLIFFS);
      Holder<ConfiguredFeature<?, ?>> TREES_LAVENDER_FIELD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_LAVENDER_FIELD);
      Holder<ConfiguredFeature<?, ?>> TREES_LUSH_DESERT = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_LUSH_DESERT);
      Holder<ConfiguredFeature<?, ?>> TREES_MAPLE_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_MAPLE_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_MEDITERRANEAN_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_MEDITERRANEAN_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_MUSKEG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_MUSKEG);
      Holder<ConfiguredFeature<?, ?>> TREES_OLD_GROWTH_DEAD_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_OLD_GROWTH_DEAD_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_MYSTIC_GROVE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_MYSTIC_GROVE);
      Holder<ConfiguredFeature<?, ?>> TREES_OMINOUS_WOODS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_OMINOUS_WOODS);
      Holder<ConfiguredFeature<?, ?>> TREES_ORCHARD = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_ORCHARD);
      Holder<ConfiguredFeature<?, ?>> TREES_ORIGIN_VALLEY = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_ORIGIN_VALLEY);
      Holder<ConfiguredFeature<?, ?>> TREES_PRAIRIE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_PRAIRIE);
      Holder<ConfiguredFeature<?, ?>> TREES_WASTELAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_WASTELAND);
      Holder<ConfiguredFeature<?, ?>> TREES_WETLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_WETLAND);
      Holder<ConfiguredFeature<?, ?>> OAK = configuredFeatureGetter.getOrThrow(TreeFeatures.OAK);
      Holder<ConfiguredFeature<?, ?>> TREES_RAINFOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_RAINFOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_RAINFOREST_CLIFFS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_RAINFOREST_CLIFFS);
      Holder<ConfiguredFeature<?, ?>> TREES_RAINFOREST_FLOODPLAIN = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_RAINFOREST_FLOODPLAIN);
      Holder<ConfiguredFeature<?, ?>> TREES_REDWOOD_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_REDWOOD_FOREST);
      Holder<ConfiguredFeature<?, ?>> OAK_BUSH = configuredFeatureGetter.getOrThrow(BOPTreeFeatures.OAK_BUSH);
      Holder<ConfiguredFeature<?, ?>> TREES_SCRUBLAND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SCRUBLAND);
      Holder<ConfiguredFeature<?, ?>> TREES_SEASONAL_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SEASONAL_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_SEASONAL_PUMPKIN_PATCH = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SEASONAL_PUMPKIN_PATCH);
      Holder<ConfiguredFeature<?, ?>> TREES_SNOWBLOSSOM_GROVE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SNOWBLOSSOM_GROVE);
      Holder<ConfiguredFeature<?, ?>> TREES_SNOWY_CONIFEROUS_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SNOWY_CONIFEROUS_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_SNOWY_MAPLE_FOREST = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SNOWY_MAPLE_FOREST);
      Holder<ConfiguredFeature<?, ?>> TREES_SUBTROPICS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_SUBTROPICS);
      Holder<ConfiguredFeature<?, ?>> TREES_TROPICS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_TROPICS);
      Holder<ConfiguredFeature<?, ?>> TREES_TUNDRA = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TREES_TUNDRA);
      Holder<ConfiguredFeature<?, ?>> TWIGLET_TREE_VOLCANO = configuredFeatureGetter.getOrThrow(BOPTreeFeatures.TWIGLET_TREE_VOLCANO);
      Holder<ConfiguredFeature<?, ?>> HIGH_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HIGH_GRASS);
      Holder<ConfiguredFeature<?, ?>> BIG_DRIPLEAF = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.BIG_DRIPLEAF);
      Holder<ConfiguredFeature<?, ?>> BIG_PUMPKIN = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.BIG_PUMPKIN);
      Holder<ConfiguredFeature<?, ?>> BRAMBLE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.BRAMBLE);
      Holder<ConfiguredFeature<?, ?>> HOT_SPRING_VENTS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.HOT_SPRING_VENTS);
      Holder<ConfiguredFeature<?, ?>> MOSS_SPLATTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.MOSS_SPLATTER);
      Holder<ConfiguredFeature<?, ?>> PUMPKIN_PATCH = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PUMPKIN_PATCH);
      Holder<ConfiguredFeature<?, ?>> RED_MAPLE_LEAF_LITTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.RED_MAPLE_LEAF_LITTER);
      Holder<ConfiguredFeature<?, ?>> ORANGE_MAPLE_LEAF_LITTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.ORANGE_MAPLE_LEAF_LITTER);
      Holder<ConfiguredFeature<?, ?>> YELLOW_MAPLE_LEAF_LITTER = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.YELLOW_MAPLE_LEAF_LITTER);
      Holder<ConfiguredFeature<?, ?>> SPARSE_DUNE_GRASS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SPARSE_DUNE_GRASS);
      Holder<ConfiguredFeature<?, ?>> ROOTED_STUMP = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.ROOTED_STUMP);
      Holder<ConfiguredFeature<?, ?>> SCATTERED_ROCKS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SCATTERED_ROCKS);
      Holder<ConfiguredFeature<?, ?>> SCRUB = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SCRUB);
      Holder<ConfiguredFeature<?, ?>> SHORT_BAMBOO = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SHORT_BAMBOO);
      Holder<ConfiguredFeature<?, ?>> TERMITE_MOUND = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.TERMITE_MOUND);
      Holder<ConfiguredFeature<?, ?>> THIN_BAMBOO = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.THIN_BAMBOO);
      Holder<ConfiguredFeature<?, ?>> SMALL_DRIPLEAF = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.SMALL_DRIPLEAF);
      Holder<ConfiguredFeature<?, ?>> FALLEN_LOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FALLEN_LOG);
      Holder<ConfiguredFeature<?, ?>> FALLEN_FIR_LOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FALLEN_FIR_LOG);
      Holder<ConfiguredFeature<?, ?>> FALLEN_BIRCH_LOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FALLEN_BIRCH_LOG);
      Holder<ConfiguredFeature<?, ?>> FALLEN_DEAD_LOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FALLEN_DEAD_LOG);
      Holder<ConfiguredFeature<?, ?>> FALLEN_JACARANDA_LOG = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.FALLEN_JACARANDA_LOG);
      Holder<ConfiguredFeature<?, ?>> HIGHLAND_ROCKS = configuredFeatureGetter.getOrThrow(MiscOverworldFeatures.FOREST_ROCK);
      Holder<ConfiguredFeature<?, ?>> COLD_DESERT_ROCKS = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.COLD_DESERT_ROCKS);
      Holder<ConfiguredFeature<?, ?>> PRISMARINE_SPIKE = configuredFeatureGetter.getOrThrow(BOPVegetationFeatures.PRISMARINE_SPIKE);
      register(
         context,
         CLOVER_NORMAL,
         PATCH_CLOVER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         CLOVER_EXTRA,
         PATCH_CLOVER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(7),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.COLD_DESERT_ROCKS,
         COLD_DESERT_ROCKS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      register(
         context,
         BOPVegetationPlacements.PRISMARINE_SPIKE,
         PRISMARINE_SPIKE,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      register(
         context,
         BOPVegetationPlacements.HIGHLAND_ROCKS,
         HIGHLAND_ROCKS,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      register(context, BOPVegetationPlacements.HUGE_TOADSTOOL, HUGE_TOADSTOOL, VegetationPlacements.worldSurfaceSquaredWithCount(2));
      register(context, BOPVegetationPlacements.HUGE_CLOVER, HUGE_CLOVER, VegetationPlacements.worldSurfaceSquaredWithCount(10));
      register(context, BOPVegetationPlacements.HUGE_FLOWER, HUGE_FLOWER, VegetationPlacements.worldSurfaceSquaredWithCount(1));
      register(context, BOPVegetationPlacements.HUGE_LILY_PAD, HUGE_LILY_PAD, VegetationPlacements.worldSurfaceSquaredWithCount(10));
      register(
         context,
         HUGE_RED_MUSHROOM_EXTRA,
         HUGE_RED_MUSHROOM,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome()
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_BARLEY,
         PATCH_BARLEY,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(10),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_BARLEY_SPARSE,
         PATCH_BARLEY,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA,
         PATCH_BLUE_HYDRANGEA,
         RarityFilter.onAverageOnceEvery(12),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_BLUE_HYDRANGEA_EXTRA,
         PATCH_BLUE_HYDRANGEA,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_BUSH_1,
         PATCH_BUSH,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_BUSH_4,
         PATCH_BUSH,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(3),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_BOG_BERRY_BUSH,
         PATCH_BERRY_BUSH,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_CATTAIL_NORMAL,
         PATCH_CATTAIL,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_CATTAIL_EXTRA,
         PATCH_CATTAIL,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(5),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_DEAD_BUSH_4,
         PATCH_DEAD_BUSH,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(4),
            new PlacementModifier[]{
               CountPlacement.of(4), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_DEAD_GRASS,
         PATCH_DEAD_GRASS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_DESERT_GRASS,
         PATCH_DESERT_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_DRY_GRASS_EXTRA,
         PATCH_DRY_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(4),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_DUNE_GRASS,
         PATCH_DUNE_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(4),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_FERN_2,
         PATCH_FERN,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_FERN_4,
         PATCH_FERN,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(4),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_FERN_8,
         PATCH_FERN,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(8),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_FLOWER_BUDS,
         PATCH_FLOWER_BUDS,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_FLOWER_BUDS_EXTRA,
         PATCH_FLOWER_BUDS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(16),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_GRASS_1,
         PATCH_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_GRASS_3,
         PATCH_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(3),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_GRASS_6,
         PATCH_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(6),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_GRASS_12,
         PATCH_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(12),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_GRASS_24,
         PATCH_GRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(24),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_ICY_IRIS,
         PATCH_ICY_IRIS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(7),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_PITCHER_PLANT,
         PATCH_PITCHER_PLANT,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_LARGE_FERN_NORMAL,
         PATCH_LARGE_FERN,
         RarityFilter.onAverageOnceEvery(7),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_LARGE_FERN_EXTRA,
         PATCH_LARGE_FERN,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_SEA_OATS,
         PATCH_SEA_OATS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(5),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_SPROUTS_1,
         PATCH_SPROUTS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_SPROUTS_5,
         PATCH_SPROUTS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_SPROUTS_10,
         PATCH_SPROUTS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_SPROUTS_15,
         PATCH_SPROUTS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(6),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_TALL_GRASS_6,
         PATCH_TALL_GRASS,
         RarityFilter.onAverageOnceEvery(8),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_TALL_GRASS_12,
         PATCH_TALL_GRASS,
         RarityFilter.onAverageOnceEvery(6),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_TALL_GRASS_24,
         PATCH_TALL_GRASS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_TALL_GRASS_64,
         PATCH_TALL_GRASS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_TALL_GRASS_128,
         PATCH_TALL_GRASS,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_TALL_LAVENDER,
         PATCH_TALL_LAVENDER,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         PATCH_TALL_LAVENDER_FOREST,
         PATCH_TALL_LAVENDER,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_TALL_WHITE_LAVENDER,
         PATCH_TALL_WHITE_LAVENDER,
         RarityFilter.onAverageOnceEvery(7),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_TINY_CACTUS,
         PATCH_TINY_CACTUS,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.PATCH_TUNDRA_SHRUBS,
         PATCH_TUNDRA_SHRUBS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(3),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(context, BOPVegetationPlacements.RAINFOREST_CLIFFS_VINES, RAINFOREST_CLIFFS_VINES, VegetationPlacements.worldSurfaceSquaredWithCount(10));
      register(
         context,
         BOPVegetationPlacements.SMALL_BROWN_MUSHROOM,
         SMALL_BROWN_MUSHROOM,
         List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(context, BOPVegetationPlacements.SMALL_TOADSTOOL, SMALL_TOADSTOOL, VegetationPlacements.worldSurfaceSquaredWithCount(2));
      register(
         context,
         BOPVegetationPlacements.SMALL_RED_MUSHROOM,
         SMALL_RED_MUSHROOM,
         List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         WASTELAND_GRASS_1,
         WASTELAND_GRASS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         WASTELAND_GRASS_2,
         WASTELAND_GRASS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.DRIPSTONE_SPLATTER,
         DRIPSTONE_SPLATTER,
         List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.MYCELIUM_SPLATTER,
         MYCELIUM_SPLATTER,
         List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.TOADSTOOL_NORMAL,
         TOADSTOOL_NORMAL,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         TOADSTOOL_EXTRA,
         TOADSTOOL_NORMAL,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         LILY_PAD_5,
         PATCH_WATERLILY,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(10),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         LILY_PAD_10,
         PATCH_WATERLILY,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(10),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         LILY_PAD_15,
         PATCH_WATERLILY,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(15),
            new PlacementModifier[]{
               CountPlacement.of(10), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         WATERLILY_FLOWERS,
         PATCH_WATERLILY_FLOWER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(3),
            new PlacementModifier[]{
               CountPlacement.of(10), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         PATCH_REED_5,
         PATCH_REED,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
      );
      register(
         context,
         PATCH_REED_10,
         PATCH_REED,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
      );
      register(
         context,
         PATCH_REED_50,
         PATCH_REED,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(25),
            new PlacementModifier[]{
               CountPlacement.of(96),
               RandomOffsetPlacement.ofTriangle(7, 3),
               BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
            }
         )
      );
      register(
         context,
         PATCH_WATERGRASS_10,
         PATCH_WATERGRASS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
      );
      register(
         context,
         PATCH_WATERGRASS_50,
         PATCH_WATERGRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(10),
            new PlacementModifier[]{
               CountPlacement.of(96),
               RandomOffsetPlacement.ofTriangle(7, 3),
               BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
            }
         )
      );
      register(
         context,
         PATCH_WATERGRASS_250,
         PATCH_WATERGRASS,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(100),
            new PlacementModifier[]{
               CountPlacement.of(96),
               RandomOffsetPlacement.ofTriangle(7, 3),
               BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, new Block[]{Blocks.WATER}))
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_LAVENDER,
         FLOWER_LAVENDER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(15),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         FLOWER_LUSH_DESERT,
         FLOWER_PURPLE_WILDFLOWERS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(6, 2),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST,
         FLOWER_CONIFEROUS_FOREST,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         FLOWER_DEFAULT_EXTENDED_6,
         FLOWER_DEFAULT_EXTENDED,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         FLOWER_DEFAULT_EXTENDED_15,
         FLOWER_DEFAULT_EXTENDED,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_FIELD,
         FLOWER_FIELD,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_OVERGROWN_GREENS,
         FLOWER_OVERGROWN_GREENS,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_MOOR,
         FLOWER_MOOR,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_MYSTIC_GROVE,
         FLOWER_MYSTIC_GROVE,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_OMINOUS_WOODS,
         FLOWER_OMINOUS_WOODS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_ORIGIN_VALLEY,
         FLOWER_ORIGIN_VALLEY,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_POPPY,
         FLOWER_POPPY,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(10),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         FLOWER_PUMPKIN_PATCH,
         FLOWER_SEASONAL_FOREST,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_RAINFOREST,
         FLOWER_RAINFOREST,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         FLOWER_SCRUBLAND,
         FLOWER_PURPLE_WILDFLOWERS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(6, 2),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_SEASONAL_FOREST,
         FLOWER_SEASONAL_FOREST,
         RarityFilter.onAverageOnceEvery(7),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_SHRUBLAND,
         FLOWER_SHRUBLAND,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_SNOWBLOSSOM_GROVE,
         FLOWER_SNOWBLOSSOM_GROVE,
         NoiseThresholdCountPlacement.of(-0.8, 5, 10),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(6, 2),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_SNOWY,
         FLOWER_SNOWY,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_SUBTROPICS,
         FLOWER_SUBTROPICS,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_TROPICS,
         FLOWER_TROPICS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_VIOLET,
         FLOWER_VIOLET,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(96), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_WASTELAND,
         FLOWER_WASTELAND,
         RarityFilter.onAverageOnceEvery(6),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_WETLAND,
         FLOWER_WETLAND,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(64),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.FLOWER_PURPLE_WILDFLOWERS,
         FLOWER_PURPLE_WILDFLOWERS,
         RarityFilter.onAverageOnceEvery(2),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(6, 2),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         BOPVegetationPlacements.GOLDENROD,
         GOLDENROD,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         LILAC_NORMAL,
         PATCH_LILAC,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         LILAC_EXTRA,
         PATCH_LILAC,
         RarityFilter.onAverageOnceEvery(1),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(context, BOPVegetationPlacements.ORIGIN_DANDELION_BONEMEAL, ORIGIN_DANDELION_BONEMEAL, PlacementUtils.isEmpty());
      register(context, BOPVegetationPlacements.ORIGIN_ROSE_BONEMEAL, ORIGIN_ROSE_BONEMEAL, PlacementUtils.isEmpty());
      register(
         context,
         PEONY,
         PATCH_PEONY,
         RarityFilter.onAverageOnceEvery(4),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         ROSE_BUSH_NORMAL,
         ROSE_BUSH,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context,
         ROSE_BUSH_EXTRA,
         ROSE_BUSH,
         RarityFilter.onAverageOnceEvery(3),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(context, BOPVegetationPlacements.SPROUT_BONEMEAL, SPROUT_BONEMEAL, PlacementUtils.isEmpty());
      register(
         context,
         BOPVegetationPlacements.SUNFLOWER,
         SUNFLOWER,
         RarityFilter.onAverageOnceEvery(5),
         InSquarePlacement.spread(),
         PlacementUtils.HEIGHTMAP,
         BiomeFilter.biome(),
         CountPlacement.of(96),
         RandomOffsetPlacement.ofTriangle(7, 3),
         BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
      );
      register(
         context, BOPVegetationPlacements.TREES_AURORAL_GARDEN, TREES_AURORAL_GARDEN, VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_BAYOU, TREES_BAYOU, waterTreePlacement(PlacementUtils.countExtra(2, 0.2F, 1)));
      register(context, BOPVegetationPlacements.TREES_BOG, TREES_BOG, VegetationPlacements.treePlacement(PlacementUtils.countExtra(10, 0.2F, 1)));
      register(
         context,
         BOPVegetationPlacements.TREES_CONIFEROUS_FOREST,
         TREES_CONIFEROUS_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(10, 0.1F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_DEAD_FOREST, TREES_DEAD_FOREST, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1F, 1)));
      register(
         context,
         BOPVegetationPlacements.TREES_DENSE_WOODLAND,
         TREES_DENSE_WOODLAND,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(12, 0.1F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_DRYLAND, TREES_DRYLAND, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1F, 1)));
      register(context, BOPVegetationPlacements.TREES_FIELD, TREES_FIELD, VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1F, 1)));
      register(
         context, BOPVegetationPlacements.TREES_FIELD_FOREST, TREES_FIELD_FOREST, VegetationPlacements.treePlacement(PlacementUtils.countExtra(9, 0.1F, 1))
      );
      register(
         context, BOPVegetationPlacements.TREES_FUNGAL_JUNGLE, TREES_FUNGAL_JUNGLE, VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.1F, 1))
      );
      register(context, TREES_FIR_CLEARING, FIR_TREE_SMALL, VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1F, 1), BOPBlocks.FIR_SAPLING));
      register(context, BOPVegetationPlacements.TREES_HOT_SPRINGS, TREES_HOT_SPRINGS, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.2F, 1)));
      register(
         context, BOPVegetationPlacements.TREES_JADE_CLIFFS, TREES_JADE_CLIFFS, VegetationPlacements.treePlacement(PlacementUtils.countExtra(30, 0.1F, 1))
      );
      register(
         context, BOPVegetationPlacements.TREES_LAVENDER_FIELD, TREES_LAVENDER_FIELD, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.2F, 9))
      );
      register(context, BOPVegetationPlacements.TREES_LUSH_DESERT, TREES_LUSH_DESERT, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.2F, 8)));
      register(
         context, BOPVegetationPlacements.TREES_MAPLE_FOREST, TREES_MAPLE_FOREST, VegetationPlacements.treePlacement(PlacementUtils.countExtra(12, 0.1F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_MEDITERRANEAN_FOREST,
         TREES_MEDITERRANEAN_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_MUSKEG, TREES_MUSKEG, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.5F, 1)));
      register(
         context,
         BOPVegetationPlacements.TREES_OLD_GROWTH_DEAD_FOREST,
         TREES_OLD_GROWTH_DEAD_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.1F, 1))
      );
      register(
         context, BOPVegetationPlacements.TREES_MYSTIC_GROVE, TREES_MYSTIC_GROVE, VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.2F, 10))
      );
      register(
         context, BOPVegetationPlacements.TREES_OMINOUS_WOODS, TREES_OMINOUS_WOODS, VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.2F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_ORCHARD, TREES_ORCHARD, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.2F, 1)));
      register(
         context, BOPVegetationPlacements.TREES_ORIGIN_VALLEY, TREES_ORIGIN_VALLEY, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.2F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_PRAIRIE, TREES_PRAIRIE, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.2F, 2)));
      register(context, BOPVegetationPlacements.TREES_WASTELAND, TREES_WASTELAND, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.2F, 1)));
      register(context, BOPVegetationPlacements.TREES_WETLAND, TREES_WETLAND, VegetationPlacements.treePlacement(PlacementUtils.countExtra(7, 0.1F, 1)));
      register(context, TREES_WOODLAND, OAK, VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1F, 1), Blocks.OAK_SAPLING));
      register(context, BOPVegetationPlacements.TREES_RAINFOREST, TREES_RAINFOREST, VegetationPlacements.treePlacement(PlacementUtils.countExtra(12, 0.2F, 1)));
      register(
         context,
         BOPVegetationPlacements.TREES_RAINFOREST_CLIFFS,
         TREES_RAINFOREST_CLIFFS,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(20, 0.2F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_RAINFOREST_FLOODPLAIN,
         TREES_RAINFOREST_FLOODPLAIN,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_REDWOOD_FOREST,
         TREES_REDWOOD_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(12, 0.2F, 1))
      );
      register(context, TREES_ROCKY_SHRUBLAND, OAK_BUSH, VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1F, 1), Blocks.OAK_SAPLING));
      register(context, TREES_SHRUBLAND, OAK_BUSH, VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.05F, 1), Blocks.OAK_SAPLING));
      register(context, BOPVegetationPlacements.TREES_SCRUBLAND, TREES_SCRUBLAND, VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.2F, 6)));
      register(
         context,
         BOPVegetationPlacements.TREES_SEASONAL_FOREST,
         TREES_SEASONAL_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(10, 0.1F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_SEASONAL_PUMPKIN_PATCH,
         TREES_SEASONAL_PUMPKIN_PATCH,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_SNOWBLOSSOM_GROVE,
         TREES_SNOWBLOSSOM_GROVE,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(7, 0.1F, 1), BOPBlocks.SNOWBLOSSOM_SAPLING)
      );
      register(
         context,
         BOPVegetationPlacements.TREES_SNOWY_CONIFEROUS_FOREST,
         TREES_SNOWY_CONIFEROUS_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1F, 1))
      );
      register(
         context,
         BOPVegetationPlacements.TREES_SNOWY_MAPLE_FOREST,
         TREES_SNOWY_MAPLE_FOREST,
         VegetationPlacements.treePlacement(PlacementUtils.countExtra(8, 0.1F, 1))
      );
      register(context, BOPVegetationPlacements.TREES_SUBTROPICS, TREES_SUBTROPICS, VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.2F, 2)));
      register(context, BOPVegetationPlacements.TREES_TROPICS, TREES_TROPICS, VegetationPlacements.treePlacement(PlacementUtils.countExtra(9, 0.2F, 1)));
      register(context, BOPVegetationPlacements.TREES_TUNDRA, TREES_TUNDRA, VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1F, 1)));
      register(context, TREES_VOLCANIC_PLAINS, TWIGLET_TREE_VOLCANO, VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1F, 1)));
      register(context, BOPVegetationPlacements.HIGH_GRASS, HIGH_GRASS, VegetationPlacements.worldSurfaceSquaredWithCount(30));
      register(
         context,
         BOPVegetationPlacements.BIG_DRIPLEAF,
         BIG_DRIPLEAF,
         List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(context, BOPVegetationPlacements.BIG_PUMPKIN, BIG_PUMPKIN, VegetationPlacements.worldSurfaceSquaredWithCount(1));
      register(
         context,
         BOPVegetationPlacements.BRAMBLE,
         BRAMBLE,
         List.of(RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.HOT_SPRING_VENTS,
         HOT_SPRING_VENTS,
         List.of(RarityFilter.onAverageOnceEvery(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.MOSS_SPLATTER,
         MOSS_SPLATTER,
         List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.PUMPKIN_PATCH,
         PUMPKIN_PATCH,
         List.of(RarityFilter.onAverageOnceEvery(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.RED_MAPLE_LEAF_LITTER,
         RED_MAPLE_LEAF_LITTER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.ORANGE_MAPLE_LEAF_LITTER,
         ORANGE_MAPLE_LEAF_LITTER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(2),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(
         context,
         BOPVegetationPlacements.YELLOW_MAPLE_LEAF_LITTER,
         YELLOW_MAPLE_LEAF_LITTER,
         Util.copyAndAdd(
            VegetationPlacements.worldSurfaceSquaredWithCount(1),
            new PlacementModifier[]{
               CountPlacement.of(32), RandomOffsetPlacement.ofTriangle(7, 3), BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
            }
         )
      );
      register(context, BOPVegetationPlacements.SPARSE_DUNE_GRASS, SPARSE_DUNE_GRASS, VegetationPlacements.worldSurfaceSquaredWithCount(1));
      register(context, BOPVegetationPlacements.ROOTED_STUMP, ROOTED_STUMP, VegetationPlacements.worldSurfaceSquaredWithCount(2));
      register(
         context,
         BOPVegetationPlacements.SCATTERED_ROCKS,
         SCATTERED_ROCKS,
         List.of(RarityFilter.onAverageOnceEvery(5), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         SCATTERED_ROCKS_HIGHLAND,
         SCATTERED_ROCKS,
         List.of(RarityFilter.onAverageOnceEvery(7), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context, SCRUB_EXTRA, SCRUB, List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context, SCRUB_NORMAL, SCRUB, List.of(RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(context, BOPVegetationPlacements.SHORT_BAMBOO, SHORT_BAMBOO, VegetationPlacements.worldSurfaceSquaredWithCount(2));
      register(
         context,
         BOPVegetationPlacements.TERMITE_MOUND,
         TERMITE_MOUND,
         List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(context, BOPVegetationPlacements.THIN_BAMBOO, THIN_BAMBOO, VegetationPlacements.worldSurfaceSquaredWithCount(5));
      register(
         context,
         BOPVegetationPlacements.SMALL_DRIPLEAF,
         SMALL_DRIPLEAF,
         List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.FALLEN_LOG,
         FALLEN_LOG,
         List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.FALLEN_FIR_LOG,
         FALLEN_FIR_LOG,
         List.of(RarityFilter.onAverageOnceEvery(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.FALLEN_BIRCH_LOG,
         FALLEN_BIRCH_LOG,
         List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.FALLEN_DEAD_LOG,
         FALLEN_DEAD_LOG,
         List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
      register(
         context,
         BOPVegetationPlacements.FALLEN_JACARANDA_LOG,
         FALLEN_JACARANDA_LOG,
         List.of(RarityFilter.onAverageOnceEvery(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())
      );
   }

   private static List<PlacementModifier> waterTreePlacement(PlacementModifier modifier) {
      return ImmutableList.builder().add(modifier).add(InSquarePlacement.spread()).add(PlacementUtils.HEIGHTMAP_TOP_SOLID).add(BiomeFilter.biome()).build();
   }

   protected static void register(
      BootstrapContext<PlacedFeature> context,
      ResourceKey<PlacedFeature> placedFeatureKey,
      Holder<ConfiguredFeature<?, ?>> configuredFeature,
      PlacementModifier... modifiers
   ) {
      register(context, placedFeatureKey, configuredFeature, List.of(modifiers));
   }

   protected static void register(
      BootstrapContext<PlacedFeature> context,
      ResourceKey<PlacedFeature> placedFeatureKey,
      Holder<ConfiguredFeature<?, ?>> configuredFeature,
      List<PlacementModifier> modifiers
   ) {
      context.register(placedFeatureKey, new PlacedFeature(configuredFeature, modifiers));
   }
}
