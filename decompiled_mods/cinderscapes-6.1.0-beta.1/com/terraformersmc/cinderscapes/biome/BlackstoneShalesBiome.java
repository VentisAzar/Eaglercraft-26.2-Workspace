package com.terraformersmc.cinderscapes.biome;

import com.terraformersmc.cinderscapes.init.CinderscapesPlacedFeatures;
import com.terraformersmc.cinderscapes.init.CinderscapesSoundEvents;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.NetherPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.attribute.AmbientAdditionsSettings;
import net.minecraft.world.attribute.AmbientMoodSettings;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.BiomeSpecialEffects.Builder;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BlackstoneShalesBiome {
   public static final ParameterPoint NOISE_POINT = Climate.parameters(0.1F, -0.05F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

   public static Biome create(BootstrapContext<Biome> registerable) {
      return new BiomeBuilder()
         .generationSettings(createGenerationSettings(registerable))
         .mobSpawnSettings(createSpawnSettings())
         .hasPrecipitation(false)
         .temperature(2.0F)
         .downfall(0.0F)
         .specialEffects(new Builder().waterColor(4159204).build())
         .putAttributes(
            EnvironmentAttributeMap.builder()
               .set(EnvironmentAttributes.AMBIENT_PARTICLES, List.of(new AmbientParticle(ParticleTypes.WHITE_ASH, 0.118093334F)))
               .set(
                  EnvironmentAttributes.AMBIENT_SOUNDS,
                  new AmbientSounds(
                     Optional.of(SoundEvents.AMBIENT_NETHER_WASTES_LOOP),
                     Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0)),
                     List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS, 0.0111))
                  )
               )
               .set(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(CinderscapesSoundEvents.BLACKSTONE_SHALES_MUSIC))
               .set(EnvironmentAttributes.FOG_COLOR, 6235392)
               .set(EnvironmentAttributes.SNOW_GOLEM_MELTS, true)
               .set(EnvironmentAttributes.WATER_FOG_COLOR, 4341314)
               .build()
         )
         .build();
   }

   private static BiomeGenerationSettings createGenerationSettings(BootstrapContext<Biome> registerable) {
      HolderGetter<ConfiguredWorldCarver<?>> configuredCarvers = registerable.lookup(Registries.CONFIGURED_CARVER);
      HolderGetter<PlacedFeature> placedFeatures = registerable.lookup(Registries.PLACED_FEATURE);
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatures, configuredCarvers
      );
      builder.addCarver(Carvers.NETHER_CAVE);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_DELTA);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_FIRE);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_SOUL_FIRE);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NETHER);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, VegetationPlacements.RED_MUSHROOM_NETHER);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED_DOUBLE);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_GOLD_DELTAS);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_QUARTZ_DELTAS);
      BiomeDefaultFeatures.addAncientDebris(builder);
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, placedFeatures.getOrThrow(CinderscapesPlacedFeatures.SHALES_SOUL_SAND));
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, placedFeatures.getOrThrow(CinderscapesPlacedFeatures.SHALES_SOUL_SOIL));
      builder.addFeature(Decoration.UNDERGROUND_DECORATION, placedFeatures.getOrThrow(CinderscapesPlacedFeatures.SHALES));
      builder.addFeature(Decoration.VEGETAL_DECORATION, placedFeatures.getOrThrow(CinderscapesPlacedFeatures.BLACKSTONE_WEEPING_VINES));
      builder.addFeature(Decoration.VEGETAL_DECORATION, placedFeatures.getOrThrow(CinderscapesPlacedFeatures.PATCH_CRIMSON_ROOTS));
      return builder.build();
   }

   private static MobSpawnSettings createSpawnSettings() {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder builder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      builder.addSpawn(MobCategory.MONSTER, 40, new SpawnerData(EntityTypes.GHAST, 1, 1));
      builder.addSpawn(MobCategory.MONSTER, 15, new SpawnerData(EntityTypes.PIGLIN, 4, 4));
      builder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.ZOMBIFIED_PIGLIN, 4, 4));
      builder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.MAGMA_CUBE, 2, 5));
      builder.addSpawn(MobCategory.CREATURE, 60, new SpawnerData(EntityTypes.STRIDER, 1, 2));
      return builder.build();
   }
}
