package com.lion.nyctophobia.world.biomes;

import com.lion.nyctophobia.data.NRegistryContext;
import com.lion.nyctophobia.init.NPlacedFeatures;
import java.util.List;
import java.util.Optional;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.attribute.AmbientAdditionsSettings;
import net.minecraft.world.attribute.AmbientMoodSettings;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.MobSpawnSettings.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;

public class HauntedForestBiomes {
   public static Biome createHauntedForest(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 3));
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.WOLF, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.SHEEP, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 1, new SpawnerData(EntityTypes.CAT, 1, 1));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addTaigaFeatures(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.HAUNTED_FOREST_TREES_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.MOSS_CARPET_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.COBWEB_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.BUSH_FEATURE));
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.6F)
         .downfall(0.9F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(7312170)
               .foliageColorOverride(7312170)
               .waterColor(11452862)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 13229530)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 8882055)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 8882055)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.GAME))
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_WARPED_FOREST_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS, 0.0111))
            )
         )
         .mobSpawnSettings(spawnSettings.build())
         .generationSettings(generationSettings.build())
         .build();
   }

   public static Biome createHauntedLakes(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 3));
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.WOLF, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.SHEEP, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 3, 5));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addHauntedLakesFeatures(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.HAUNTED_FOREST_TREES_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.MOSS_CARPET_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.COBWEB_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.BUSH_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.SOUL_LIGHT_FEATURE));
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.6F)
         .downfall(0.9F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(8299824)
               .foliageColorOverride(8299824)
               .waterColor(10160412)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 14159144)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 11711154)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 11711154)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.GAME))
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS, 0.0111))
            )
         )
         .mobSpawnSettings(spawnSettings.build())
         .generationSettings(generationSettings.build())
         .build();
   }

   public static Biome createErodedHauntedForest(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.MONSTER, 8, new SpawnerData(EntityTypes.WITHER_SKELETON, 2, 3));
      spawnSettings.addSpawn(MobCategory.MONSTER, 8, new SpawnerData(EntityTypes.SKELETON, 1, 2));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.BAT, 1, 1));
      spawnSettings.addSpawn(MobCategory.CREATURE, 1, new SpawnerData(EntityTypes.CAT, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addTaigaFeatures(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.ERODED_HAUNTED_FOREST_TREES_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.FALLEN_TREE_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.COBWEB_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.BUSH_FEATURE));
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.4F)
         .downfall(0.4F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(7842607)
               .foliageColorOverride(7842607)
               .waterColor(11452862)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 13229530)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 7039851)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 7039851)
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.GAME))
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS, 0.0111))
            )
         )
         .mobSpawnSettings(spawnSettings.build())
         .generationSettings(generationSettings.build())
         .build();
   }

   private static void addBasicFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings) {
      BiomeDefaultFeatures.addDefaultCarversAndLakes(generationSettings);
      BiomeDefaultFeatures.addDefaultCrystalFormations(generationSettings);
      BiomeDefaultFeatures.addDefaultMonsterRoom(generationSettings);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(generationSettings);
      BiomeDefaultFeatures.addDefaultSprings(generationSettings);
      BiomeDefaultFeatures.addSurfaceFreezing(generationSettings);
   }

   private static void addTaigaFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings) {
      BiomeDefaultFeatures.addMossyStoneBlock(generationSettings);
      BiomeDefaultFeatures.addFerns(generationSettings);
      BiomeDefaultFeatures.addDefaultOres(generationSettings);
      BiomeDefaultFeatures.addDefaultSoftDisks(generationSettings);
      BiomeDefaultFeatures.addGiantTaigaVegetation(generationSettings);
      BiomeDefaultFeatures.addDefaultMushrooms(generationSettings);
      BiomeDefaultFeatures.addDefaultExtraVegetation(generationSettings, true);
   }

   private static void addHauntedLakesFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings) {
      BiomeDefaultFeatures.addDefaultOres(generationSettings);
      BiomeDefaultFeatures.addSwampClayDisk(generationSettings);
      BiomeDefaultFeatures.addMossyStoneBlock(generationSettings);
      BiomeDefaultFeatures.addFerns(generationSettings);
      BiomeDefaultFeatures.addGiantTaigaVegetation(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_WATERLILY);
      BiomeDefaultFeatures.addDefaultMushrooms(generationSettings);
      BiomeDefaultFeatures.addSwampExtraVegetation(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
   }
}
