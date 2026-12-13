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

public class Marshlands {
   public static Biome createMarshlands(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.FROG, 2, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.SHEEP, 2, 4));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.BAT, 1, 2));
      spawnSettings.addSpawn(MobCategory.AMBIENT, 10, new SpawnerData(EntityTypes.BAT, 8, 8));
      spawnSettings.addSpawn(MobCategory.MONSTER, 8, new SpawnerData(EntityTypes.SLIME, 1, 2));
      spawnSettings.addSpawn(MobCategory.MONSTER, 4, new SpawnerData(EntityTypes.WITCH, 1, 1));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addWetlandFeatures(generationSettings, entries);
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.7F)
         .downfall(0.9F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(7240261)
               .foliageColorOverride(6912319)
               .waterColor(5464378)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 3884329)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 10133656)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 10133656)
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

   private static void addBasicFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings) {
      BiomeDefaultFeatures.addDefaultCarversAndLakes(generationSettings);
      BiomeDefaultFeatures.addDefaultMonsterRoom(generationSettings);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(generationSettings);
      BiomeDefaultFeatures.addDefaultSprings(generationSettings);
      BiomeDefaultFeatures.addSurfaceFreezing(generationSettings);
      BiomeDefaultFeatures.addDefaultOres(generationSettings);
      BiomeDefaultFeatures.addSwampClayDisk(generationSettings);
   }

   private static void addWetlandFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings, NRegistryContext<Biome> entries) {
      generationSettings.addFeature(Decoration.LAKES, entries.ref(NPlacedFeatures.MARSH_POOL_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_TALL_GRASS_2);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_SWAMP);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_WATERLILY);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_SWAMP);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_SWAMP);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.MARSH_THICKET_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.MARSH_ROOTS_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.MARSH_CANDLE_FEATURE));
   }
}
