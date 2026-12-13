package com.lion.nyctophobia.world.biomes;

import com.lion.nyctophobia.data.NRegistryContext;
import com.lion.nyctophobia.init.NPlacedFeatures;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.attribute.AmbientAdditionsSettings;
import net.minecraft.world.attribute.AmbientMoodSettings;
import net.minecraft.world.attribute.AmbientParticle;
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

public class BurntForest {
   public static Biome createBurntForest(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      spawnSettings.addSpawn(MobCategory.MONSTER, 10, new SpawnerData(EntityTypes.SKELETON, 2, 4));
      spawnSettings.addSpawn(MobCategory.MONSTER, 5, new SpawnerData(EntityTypes.WITHER_SKELETON, 1, 2));
      spawnSettings.addSpawn(MobCategory.MONSTER, 4, new SpawnerData(EntityTypes.SILVERFISH, 1, 2));
      spawnSettings.addSpawn(MobCategory.CREATURE, 10, new SpawnerData(EntityTypes.BAT, 1, 2));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      addBasicFeatures(generationSettings);
      addBurntFeatures(generationSettings, entries);
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.5F)
         .downfall(0.2F)
         .specialEffects(
            new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder()
               .grassColorOverride(7565416)
               .foliageColorOverride(6183506)
               .waterColor(6512986)
               .build()
         )
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 4868162)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 5789784)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 5789784)
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ASH, 0.09F))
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
      BiomeDefaultFeatures.addDefaultOres(generationSettings);
      BiomeDefaultFeatures.addDefaultSoftDisks(generationSettings);
   }

   private static void addBurntFeatures(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings, NRegistryContext<Biome> entries) {
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_DEAD_BUSH);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.BURNT_FOREST_TREES_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.BURNT_LICHEN_FEATURE));
   }
}
