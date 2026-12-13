package com.lion.nyctophobia.world.biomes;

import com.lion.nyctophobia.data.NRegistryContext;
import com.lion.nyctophobia.init.NPlacedFeatures;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.MobSpawnSettings.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;

public class AncientDeadCoralReef {
   public static Biome createAncientDeadCoralReef(NRegistryContext<Biome> entries) {
      Builder spawnSettings = new Builder();
      BiomeDefaultFeatures.oceanSpawns(spawnSettings, 3, 4, 15);
      spawnSettings.addSpawn(MobCategory.WATER_AMBIENT, 15, new SpawnerData(EntityTypes.SALMON, 1, 5));
      spawnSettings.addSpawn(MobCategory.WATER_AMBIENT, 15, new SpawnerData(EntityTypes.PUFFERFISH, 1, 3));
      BiomeDefaultFeatures.commonSpawns(spawnSettings);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder generationSettings = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         entries.placedFeatures(), entries.configuredCarvers()
      );
      BiomeDefaultFeatures.addDefaultCarversAndLakes(generationSettings);
      BiomeDefaultFeatures.addDefaultCrystalFormations(generationSettings);
      BiomeDefaultFeatures.addDefaultMonsterRoom(generationSettings);
      BiomeDefaultFeatures.addDefaultUndergroundVariety(generationSettings);
      BiomeDefaultFeatures.addDefaultSprings(generationSettings);
      BiomeDefaultFeatures.addSurfaceFreezing(generationSettings);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, AquaticPlacements.WARM_OCEAN_VEGETATION);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_WARM);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, AquaticPlacements.KELP_WARM);
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.ANCIENT_DEAD_REEF_VEGETATION_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.ANCIENT_DEAD_REEF_WATER_VEGETATION_PLACED));
      generationSettings.addFeature(Decoration.VEGETAL_DECORATION, entries.ref(NPlacedFeatures.DEAD_CORAL_PATCH_FEATURE));
      return new BiomeBuilder()
         .hasPrecipitation(true)
         .temperature(0.5F)
         .downfall(0.5F)
         .specialEffects(new net.minecraft.world.level.biome.BiomeSpecialEffects.Builder().waterColor(16777215).build())
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 16777215)
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 12638463)
         .setAttribute(EnvironmentAttributes.SKY_COLOR, 12638463)
         .mobSpawnSettings(spawnSettings.build())
         .generationSettings(generationSettings.build())
         .build();
   }
}
