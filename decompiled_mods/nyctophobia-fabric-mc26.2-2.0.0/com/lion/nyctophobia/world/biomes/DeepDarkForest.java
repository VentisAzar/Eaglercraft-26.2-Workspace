package com.lion.nyctophobia.world.biomes;

import com.lion.nyctophobia.data.NRegistryContext;
import com.lion.nyctophobia.init.NPlacedFeatures;
import java.util.List;
import java.util.Optional;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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

public class DeepDarkForest {
   public static Biome createDeepDarkForest(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.CREATURE, 8, new SpawnerData(EntityTypes.FOX, 2, 3));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.SHEEP, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.COW, 3, 5));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.PIG, 3, 5));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addTaigaFeatures(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.DEEP_DARK_FOREST_VEGETATION_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.TG_PATCH_LARGE_FERN));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.DEEP_DARK_FOREST_BUSH_FEATURE));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.TG_PATCH_MEADOW_FLOWER));
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.7F)
         .downfall(0.8F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(7180332)
               .foliageColorOverride(4226851)
               .waterColor(10160412)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 14159144)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 12638463)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, getSkyColor(0.7F))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.GAME))
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_ADDITIONS, 0.0111))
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

   protected static int getSkyColor(float temperature) {
      float f = temperature / 3.0F;
      f = Mth.clamp(f, -1.0F, 1.0F);
      return Mth.hsvToRgb(0.62222224F - f * 0.05F, 0.5F + f * 0.1F, 1.0F);
   }
}
