package biomesoplenty.biome;

import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.worldgen.carver.BOPConfiguredCarvers;
import biomesoplenty.worldgen.placement.BOPCavePlacements;
import biomesoplenty.worldgen.placement.BOPMiscOverworldPlacements;
import biomesoplenty.worldgen.placement.BOPVegetationPlacements;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.BiomeSpecialEffects.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPOverworldBiomes {
   protected static int calculateSkyColor(float color) {
      float $$1 = color / 3.0F;
      $$1 = Mth.clamp($$1, -1.0F, 1.0F);
      return Mth.hsvToRgb(0.62222224F - $$1 * 0.05F, 0.5F + $$1 * 0.1F, 1.0F);
   }

   private static BiomeBuilder baseBiome(float p_453538_, float p_455956_) {
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(p_453538_)
         .downfall(p_455956_)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, calculateSkyColor(p_453538_))
         .specialEffects(new Builder().waterColor(4159204).build());
   }

   private static void addFeature(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder, Decoration step, ResourceKey<PlacedFeature> feature) {
      builder.addFeature(step, feature);
   }

   private static void globalOverworldGeneration(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder) {
      BiomeDefaultFeatures.addDefaultCarversAndLakes(builder);
      BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
      BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
      BiomeDefaultFeatures.addDefaultSprings(builder);
      BiomeDefaultFeatures.addSurfaceFreezing(builder);
   }

   private static void globalOverworldGenerationNoLavaLakes(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder) {
      builder.addCarver(Carvers.CAVE);
      builder.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
      builder.addCarver(Carvers.CANYON);
      builder.addFeature(Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
      BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
      BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
      BiomeDefaultFeatures.addDefaultSprings(builder);
      BiomeDefaultFeatures.addSurfaceFreezing(builder);
   }

   public static Biome auroralGarden(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPVegetationPlacements.PRISMARINE_SPIKE);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_AURORAL_GARDEN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_VIOLET);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_ICY_IRIS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(-0.25F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 329011)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 15793661)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 12446972)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.white(0.2F))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE))
         .specialEffects(new Builder().waterColor(3750089).grassColorOverride(14417148).foliageColorOverride(13762559).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome bayou(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder, 70);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.SLIME, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 30, new SpawnerData(EntityTypes.BOGGED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_BAYOU);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_CATTAIL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(0.95F, 0.9F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 794908)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP))
         .specialEffects(new Builder().waterColor(6467460).grassColorOverride(7318096).foliageColorOverride(9165671).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome bog(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder, 70);
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.SLIME, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 30, new SpawnerData(EntityTypes.BOGGED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addSwampExtraVegetation(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_BOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BOG_BERRY_BUSH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.2F, 0.5F)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(11048279).foliageColorOverride(13008731).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome coldDesert(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.creatureGenerationProbability(0.07F);
      BiomeDefaultFeatures.snowySpawns(spawnBuilder, true);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 2, new SpawnerData(EntityTypes.WOLF, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPVegetationPlacements.COLD_DESERT_ROCKS);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_1);
      return baseBiome(0.25F, 0.0F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(11375460).foliageColorOverride(11904876).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome coniferousForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean isSnowy) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      if (!isSnowy) {
         BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      }

      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      if (isSnowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWY_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
      }

      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(isSnowy ? -0.25F : 0.45F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome crag(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.GOAT, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.CRAG_MOSS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.CRAG_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return baseBiome(0.6F, 0.6F)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome deadForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_2);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DEAD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return baseBiome(0.2F, 0.3F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(12234084).foliageColorOverride(12040035).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome dryland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.CHICKEN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.COW, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.WOLF, 2, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 80, new SpawnerData(EntityTypes.HUSK, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.PARCHED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DRY_GRASS_DESERT);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DRYLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TINY_CACTUS);
      return baseBiome(0.85F, 0.05F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 12638463)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 10395135)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(15065001).foliageColorOverride(14344371).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome duneBeach(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_SAND);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DUNE_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SEA_OATS);
      return baseBiome(0.7F, 0.4F).mobSpawnSettings(spawnBuilder.build()).generationSettings(biomeBuilder.build()).build();
   }

   public static Biome field(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean forest) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SUNFLOWER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_FIELD);
      if (forest) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIELD_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_15);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIELD);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_WHITE_LAVENDER);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      }

      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_PURPLE_WILDFLOWERS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.4F, 0.7F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_FOREST))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(6533741).foliageColorOverride(6533741).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome firClearing(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FIR_CLEARING);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_FIR_LOG);
      if (!snowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_1);
      }

      return baseBiome(snowy ? -0.25F : 0.45F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome floodplain(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder, 70);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.SLIME, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 30, new SpawnerData(EntityTypes.BOGGED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER_EXTRA);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST_FLOODPLAIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_LILY_PAD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WATERLILY_FLOWERS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_50);
      return baseBiome(1.2F, 2.0F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 268844)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE))
         .specialEffects(new Builder().waterColor(4172478).grassColorOverride(8377405).foliageColorOverride(6016293).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome fungalJungle(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_FUNGAL_JUNGLE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_TOADSTOOL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_TOADSTOOL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.DRIPSTONE_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      return baseBiome(0.9F, 0.9F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 274200)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 14806371)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 6479082)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.color(0.4F, 16744383))
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE))
         .specialEffects(new Builder().waterColor(4185956).grassColorOverride(13428005).foliageColorOverride(14738722).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome glowingGrotto(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addPlainGrass(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addPlainVegetation(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWING_GROTTO_VEGETATION);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWING_GROTTO_MUD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GLOWWORM_SILK_STRANDS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.GIANT_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.HUGE_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.MEDIUM_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.SMALL_GLOWSHROOM_CAVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.EXTRA_GLOW_LICHEN);
      return baseBiome(0.5F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 2062519)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 4229850)
         .setAttribute(EnvironmentAttributes.BLOCK_LIGHT_TINT, 4229850)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.75F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_LUSH_CAVES))
         .specialEffects(new Builder().waterColor(8911359).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome gravelBeach(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRAVEL);
      return baseBiome(0.45F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 329011)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4020182).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome highland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.GOAT, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPVegetationPlacements.HIGHLAND_ROCKS);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCATTERED_ROCKS_HIGHLAND);
      return baseBiome(0.6F, 0.6F)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome hotSprings(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 10, new SpawnerData(EntityTypes.SULFUR_CUBE, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_HOT_SPRING);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_CALCITE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_BASALT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_PACKED_MUD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_CINNABAR);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_ORPIMENT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_SULFUR);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_HOT_SPRING_SPHALERITE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_HOT_SPRINGS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.THIN_BAMBOO);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HOT_SPRING_VENTS);
      return baseBiome(0.17F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 270131)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SULFUR_CAVES))
         .specialEffects(new Builder().waterColor(4445678).grassColorOverride(8434839).foliageColorOverride(6332795).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome jadeCliffs(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 1, new SpawnerData(EntityTypes.PANDA, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      addFeature(biomeBuilder, Decoration.RAW_GENERATION, BOPMiscOverworldPlacements.JADE_CLIFFS_ERODED_PILLARS);
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_JADE_CLIFFS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(0.8F, 0.85F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 12308949)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 12045485)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(8168808).foliageColorOverride(9156462).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome lavenderField(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_LAVENDER_FIELD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_JACARANDA_LOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_LAVENDER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_LAVENDER);
      return baseBiome(0.8F, 0.7F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(10601325).foliageColorOverride(10601325).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome lushDesert(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.desertSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_HOT_SPRING);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_WATER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_CACTUS_DECORATED);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_LUSH_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_LUSH_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DRY_GRASS_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SPARSE_DUNE_GRASS);
      return baseBiome(0.9F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 267827)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DESERT))
         .specialEffects(new Builder().waterColor(4566514).grassColorOverride(15720834).foliageColorOverride(13881686).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome lushSavanna(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 80, new SpawnerData(EntityTypes.HUSK, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.PARCHED, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 6, new SpawnerData(EntityTypes.ARMADILLO, 1, 2));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.WOLF, 4, 8));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DRY_GRASS_BADLANDS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_POPPY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FLOWER_BUDS_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return baseBiome(0.9F, 0.5F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 267827)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DESERT))
         .specialEffects(new Builder().waterColor(4566514).grassColorOverride(15720834).foliageColorOverride(13881686).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome mapleWoods(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      BiomeDefaultFeatures.addRareBerryBushes(biomeBuilder);
      if (!snowy) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MAPLE_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RED_MAPLE_LEAF_LITTER);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWY_MAPLE_FOREST);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWY);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      }

      return baseBiome(snowy ? -0.25F : 0.25F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome marsh(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder, 70);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.CHICKEN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.SLIME, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 30, new SpawnerData(EntityTypes.BOGGED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_WATER_MARSH);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_FIREFLY_BUSH_NEAR_WATER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_50);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_128);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_250);
      return baseBiome(0.65F, 0.4F)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome mediterraneanForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_CALCITE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MEDITERRANEAN_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PEONY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return baseBiome(0.8F, 0.275F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 267827)
         .specialEffects(new Builder().waterColor(4566514).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome moor(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.GOAT, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_RIVER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_MOOR);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_VIOLET);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCRUB_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      return baseBiome(0.6F, 0.6F)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(7449200).foliageColorOverride(7914605).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome muskeg(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MUSKEG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_BROWN_MUSHROOM);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.MUD_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_1);
      return baseBiome(0.0F, 0.6F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(9737838).foliageColorOverride(9280363).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome mysticGrove(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.FOX, 2, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.ALLAY, 1, 1));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.WOLF, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 5, new SpawnerData(EntityTypes.ZOMBIE_VILLAGER, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SLIME, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 20, new SpawnerData(EntityTypes.WITCH, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_MYSTIC_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_MYSTIC_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_RED_MUSHROOM_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_RED_MUSHROOM);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILAC_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return baseBiome(0.7F, 0.8F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 3015987)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 16763354)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 11202559)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.color(0.6F, 8388596))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE))
         .specialEffects(new Builder().waterColor(10239972).grassColorOverride(6934491).foliageColorOverride(7397557).dryFoliageColorOverride(9411183).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome oldGrowthDeadForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH_2);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_OLD_GROWTH_DEAD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_DEAD_LOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.3F, 0.3F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(12234084).foliageColorOverride(12040035).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome ominousWoods(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.caveSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.ILLUSIONER, 2, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SPIDER, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SLIME, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 10, new SpawnerData(EntityTypes.ENDERMAN, 1, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 5, new SpawnerData(EntityTypes.WITCH, 1, 1));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 2, new SpawnerData(EntityTypes.WOLF, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_OMINOUS_WOODS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_OMINOUS_WOODS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.6F, 0.6F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 656140)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 7897509)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 8692172)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.color(0.8F, 6712716))
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.15F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.15F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.15F)
         .specialEffects(new Builder().waterColor(3220294).grassColorOverride(4999792).foliageColorOverride(7030908).dryFoliageColorOverride(8744290).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome orchard(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ORCHARD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_15);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(0.8F, 0.4F)
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(11131753).foliageColorOverride(13236061).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome originValley(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean snowy) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SPIDER, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 95, new SpawnerData(EntityTypes.ZOMBIE, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SKELETON, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.CREEPER, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.SLIME, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(BOPConfiguredCarvers.ORIGIN_CAVE);
      BiomeDefaultFeatures.addDefaultMonsterRoom(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSprings(biomeBuilder);
      BiomeDefaultFeatures.addSurfaceFreezing(biomeBuilder);
      addFeature(biomeBuilder, Decoration.TOP_LAYER_MODIFICATION, BOPMiscOverworldPlacements.ORIGIN_GRAVEL_CLIFFS);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIRT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRAVEL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_UPPER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_COAL_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_UPPER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_MIDDLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_IRON_SMALL);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GOLD_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_REDSTONE_LOWER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_MEDIUM);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_LARGE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIAMOND_BURIED);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ORIGIN_VALLEY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_ORIGIN_VALLEY);
      return baseBiome(snowy ? -0.25F : 0.6F, 0.6F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 329011)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 12638463)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 8961023)
         .setAttribute(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, false)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_ORIGIN_VALLEY))
         .specialEffects(new Builder().waterColor(2110207).grassColorOverride(10157919).foliageColorOverride(3866368).dryFoliageColorOverride(3866368).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome overgrownGreens(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_OVERGROWN_GREENS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_FLOWER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FLOWER_BUDS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HIGH_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.CLOVER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.HUGE_CLOVER);
      return baseBiome(0.6F, 0.9F)
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(6209386).foliageColorOverride(5618801).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome pasture(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BARLEY);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_64);
      return baseBiome(0.8F, 0.3F)
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(15002231).foliageColorOverride(13100658).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome prairie(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.WILDFLOWERS_BIRCH_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_PRAIRIE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_CONIFEROUS_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROOTED_STUMP);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.GOLDENROD);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      return baseBiome(0.8F, 0.3F)
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(15002231).foliageColorOverride(13100658).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome pumpkinPatch(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SEASONAL_PUMPKIN_PATCH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_PUMPKIN_PATCH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_BIRCH_LOG);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BARLEY_SPARSE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.BIG_PUMPKIN);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PUMPKIN_PATCH);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.YELLOW_MAPLE_LEAF_LITTER);
      return baseBiome(0.4F, 0.8F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_FOREST))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(14532426).foliageColorOverride(13553994).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome rainforest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.CHICKEN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 40, new SpawnerData(EntityTypes.PARROT, 1, 2));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 2, new SpawnerData(EntityTypes.OCELOT, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_ORANGE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      BiomeDefaultFeatures.addJungleMelons(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_PITCHER_PLANT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.BIG_DRIPLEAF);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SMALL_DRIPLEAF);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return baseBiome(1.2F, 2.0F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 274214)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE))
         .specialEffects(new Builder().waterColor(4186009).grassColorOverride(11002176).foliageColorOverride(8970560).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome rockyRainforest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.CHICKEN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 40, new SpawnerData(EntityTypes.PARROT, 1, 2));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 2, new SpawnerData(EntityTypes.OCELOT, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_ORANGE_SAND);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_WATER_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_RAINFOREST_CLIFFS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_RAINFOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RAINFOREST_CLIFFS_VINES);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_24);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return baseBiome(1.2F, 2.0F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 274214)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE))
         .specialEffects(new Builder().waterColor(4186009).grassColorOverride(11002176).foliageColorOverride(8970560).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome redwoodForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGenerationNoLavaLakes(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_REDWOOD_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_LARGE_FERN_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.MOSS_SPLATTER);
      return baseBiome(0.8F, 0.6F)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.625F)
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_FOREST))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(11916636).foliageColorOverride(9355074).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome rockyShrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.LLAMA, 4, 6));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_ROCKY_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.6F, 0.05F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome scrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 6, new SpawnerData(EntityTypes.ARMADILLO, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPVegetationPlacements.TERMITE_MOUND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DRY_GRASS_BADLANDS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SCRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SCRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCRUB_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DESERT_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_6);
      return baseBiome(1.1F, 0.15F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome shrubland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SHRUBLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_4);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILAC_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(0.6F, 0.05F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome seasonalForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultFlowers(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, false);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SEASONAL_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SEASONAL_FOREST);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.RED_MAPLE_LEAF_LITTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ORANGE_MAPLE_LEAF_LITTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.YELLOW_MAPLE_LEAF_LITTER);
      return baseBiome(0.4F, 0.8F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(14522954).foliageColorOverride(13742666).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome snowblossomGrove(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 12, new SpawnerData(EntityTypes.SHEEP, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 4, new SpawnerData(EntityTypes.RABBIT, 2, 3));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addMossyStoneBlock(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SNOWBLOSSOM_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SNOWBLOSSOM_GROVE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_3);
      return baseBiome(-0.25F, 0.8F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_CHERRY_GROVE))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(9349259).foliageColorOverride(7705454).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome spiderNest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.CAVE_SPIDER, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addPlainGrass(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addPlainVegetation(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.HANGING_COBWEBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.CORNER_COBWEBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.WEBBING);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.SPIDER_EGGS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPCavePlacements.STRINGY_COBWEB);
      return baseBiome(0.5F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES))
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome subtropics(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.plainsSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_SURFACE_CLAY);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE_DESERT);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_FIREFLY_BUSH_NEAR_WATER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_SUBTROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_SUBTROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_6);
      return baseBiome(0.6F, 0.7F)
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(8833148).foliageColorOverride(6797676).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome tropics(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.CHICKEN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 40, new SpawnerData(EntityTypes.PARROT, 1, 2));
      spawnBuilder.addSpawn(MobCategory.WATER_AMBIENT, 15, new SpawnerData(EntityTypes.PUFFERFISH, 1, 3));
      spawnBuilder.addSpawn(MobCategory.WATER_AMBIENT, 25, new SpawnerData(EntityTypes.TROPICAL_FISH, 8, 8));
      spawnBuilder.addSpawn(MobCategory.WATER_CREATURE, 10, new SpawnerData(EntityTypes.SQUID, 4, 4));
      spawnBuilder.addSpawn(MobCategory.WATER_CREATURE, 2, new SpawnerData(EntityTypes.DOLPHIN, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SAND_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_WHITE_SANDSTONE);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE);
      BiomeDefaultFeatures.addJungleMelons(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_TROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_TROPICS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BLUE_HYDRANGEA_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SHORT_BAMBOO);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(0.95F, 1.0F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 270131)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 11726335)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 6733055)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.white(0.0F))
         .setAttribute(EnvironmentAttributes.INCREASED_FIRE_BURNOUT, true)
         .setAttribute(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, false)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JUNGLE))
         .specialEffects(new Builder().waterColor(4445678).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome tundra(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 5, new SpawnerData(EntityTypes.WOLF, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_GRAVEL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_TUNDRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TUNDRA_SHRUBS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.SCATTERED_ROCKS);
      return baseBiome(0.2F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(12616537).foliageColorOverride(12949340).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome volcano(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_LAVA_SURFACE_EXTRA);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_LAVA_VOLCANO);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_SMOOTH_BASALT);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_BLACK_SANDSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPMiscOverworldPlacements.DISK_VOLCANO_MAGMA);
      BiomeDefaultFeatures.addExtraEmeralds(biomeBuilder);
      BiomeDefaultFeatures.addInfestedStone(biomeBuilder);
      return baseBiome(0.95F, 0.3F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 267827)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 8355711)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.color(1.0F, 8355711))
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_JAGGED_PEAKS))
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.WHITE_ASH, 0.059046667F))
         .specialEffects(new Builder().waterColor(4566514).grassColorOverride(4878395).foliageColorOverride(5537090).dryFoliageColorOverride(9927274).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome volcanicPlains(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LAKES, BOPMiscOverworldPlacements.LAKE_OBSIDIAN);
      addFeature(biomeBuilder, Decoration.FLUID_SPRINGS, BOPMiscOverworldPlacements.SPRING_LAVA_VOLCANO);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_VOLCANIC_PLAINS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPMiscOverworldPlacements.MOSSY_BLACK_SAND_SPLATTER);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_BUSH_1);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_SPROUTS_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      return baseBiome(0.95F, 0.3F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 267827)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.CLOUD_COLOR, ARGB.color(0.8F, 12500670))
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .specialEffects(new Builder().waterColor(4566514).grassColorOverride(4878395).foliageColorOverride(5537090).dryFoliageColorOverride(10514269).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome wasteland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawnWithZombieHorse(spawnBuilder);
      spawnBuilder.addSpawn(MobCategory.MONSTER, 80, new SpawnerData(EntityTypes.HUSK, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.PARCHED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WASTELAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_WASTELAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_2);
      return baseBiome(2.0F, 0.0F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 789507)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 14409153)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 9020343)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.25F)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DESERT))
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.MYCELIUM, 0.00357F))
         .specialEffects(
            new Builder().waterColor(4405025).grassColorOverride(11375460).foliageColorOverride(11904876).dryFoliageColorOverride(10520931).build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome wastelandSteppe(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawnWithZombieHorse(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.WASTELAND_GRASS_2);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
      return baseBiome(2.0F, 0.0F)
         .hasPrecipitation(false)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 526363)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.5F)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 13490911)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 8169686)
         .modifyAttribute(EnvironmentAttributes.FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.375F)
         .modifyAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.375F)
         .modifyAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.375F)
         .setAttribute(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_DESERT))
         .specialEffects(
            new Builder().waterColor(4216450).grassColorOverride(13220230).foliageColorOverride(13091727).dryFoliageColorOverride(10585172).build()
         )
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome wetland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder, 70);
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.SLIME, 1, 1));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 30, new SpawnerData(EntityTypes.BOGGED, 4, 4));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addSwampClayDisk(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_ORES, BOPMiscOverworldPlacements.DISK_MUD);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addLeafLitterPatch(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WETLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_WETLAND);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_CATTAIL_EXTRA);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_FERN_8);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.LILY_PAD_10);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TOADSTOOL_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_REED_5);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_WATERGRASS_10);
      return baseBiome(0.6F, 0.7F)
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 787227)
         .modifyAttribute(EnvironmentAttributes.WATER_FOG_END_DISTANCE, FloatModifier.MULTIPLY, 0.85F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.MUSIC_BIOME_SWAMP))
         .specialEffects(new Builder().waterColor(2564473).grassColorOverride(5935967).foliageColorOverride(5215831).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome woodland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter, boolean dense) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      BiomeDefaultFeatures.commonSpawns(spawnBuilder);
      BiomeDefaultFeatures.farmAnimals(spawnBuilder);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      globalOverworldGeneration(biomeBuilder);
      BiomeDefaultFeatures.addDefaultOres(biomeBuilder);
      BiomeDefaultFeatures.addDefaultSoftDisks(biomeBuilder);
      BiomeDefaultFeatures.addDefaultMushrooms(biomeBuilder);
      BiomeDefaultFeatures.addDefaultExtraVegetation(biomeBuilder, true);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FLOWER_DEFAULT_EXTENDED_6);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.ROSE_BUSH_NORMAL);
      addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.FALLEN_LOG);
      if (dense) {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_DENSE_WOODLAND);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_12);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_12);
      } else {
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_TALL_GRASS_6);
         addFeature(biomeBuilder, Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.TREES_WOODLAND);
      }

      return baseBiome(0.8F, 0.5F)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_NOSTALGIC))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(10273849).foliageColorOverride(8762376).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }
}
