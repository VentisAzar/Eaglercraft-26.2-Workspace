package biomesoplenty.biome;

import biomesoplenty.api.sound.BOPSounds;
import biomesoplenty.worldgen.placement.BOPNetherPlacements;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.NetherPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.biome.BiomeSpecialEffects.Builder;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPNetherBiomes {
   private static BiomeBuilder baseBiome() {
      return new BiomeBuilder().hasPrecipitation(false).temperature(2.0F).downfall(0.0F).specialEffects(new Builder().waterColor(4159204).build());
   }

   private static void addFeature(net.minecraft.world.level.biome.BiomeGenerationSettings.Builder builder, Decoration step, ResourceKey<PlacedFeature> feature) {
      builder.addFeature(step, feature);
   }

   public static Biome crystallineChasm(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.CREATURE, 60, new SpawnerData(EntityTypes.STRIDER, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.RED_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.LOCAL_MODIFICATIONS, BOPNetherPlacements.LARGE_ROSE_QUARTZ);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SMALL_CRYSTAL);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 5832748)
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0)),
               Collections.emptyList()
            )
         )
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ELECTRIC_SPARK, 8.925E-4F))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_CRYSTALLINE_CHASM))
         .specialEffects(new Builder().waterColor(4159204).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome eruptingInferno(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.GHAST, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 2, new SpawnerData(EntityTypes.MAGMA_CUBE, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 60, new SpawnerData(EntityTypes.ZOMBIFIED_PIGLIN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 15, new SpawnerData(EntityTypes.PIGLIN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 1, new SpawnerData(EntityTypes.ENDERMAN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 100, new SpawnerData(EntityTypes.STRIDER, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_SOUL_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_LAVA_LAKE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_LAVA_SPRING);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.INFERNO_SPLATTER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.LARGE_FUMAROLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SMALL_FUMAROLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.ORPIMENT_BUD);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.ORPIMENT_CLUSTER);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 5188371)
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS, 0.0111))
            )
         )
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SMOKE, 2.3065104E-4F))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_ERUPTING_INFERNO))
         .specialEffects(new Builder().waterColor(4159204).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome undergrowth(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.GHAST, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 2, new SpawnerData(EntityTypes.MAGMA_CUBE, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 9, new SpawnerData(EntityTypes.HOGLIN, 3, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 60, new SpawnerData(EntityTypes.STRIDER, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.PATCH_SOUL_FIRE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE_EXTRA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.GLOWSTONE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, VegetationPlacements.RED_MUSHROOM_NETHER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.TREES_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.FLOWER_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_BRAMBLE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.SPROUTS_UNDERGROWTH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.DEAD_GRASS_45);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_VINES);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 1843465)
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_WARPED_FOREST_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_NETHER_WASTES_ADDITIONS, 0.0111))
            )
         )
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SPORE_BLOSSOM_AIR, 0.00357F))
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_UNDERGROWTH))
         .specialEffects(new Builder().waterColor(4159204).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome visceralHeap(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.GHAST, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 100, new SpawnerData(EntityTypes.ZOMBIFIED_PIGLIN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.CREATURE, 60, new SpawnerData(EntityTypes.STRIDER, 1, 2));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carvers.NETHER_CAVE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_OPEN);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, OrePlacements.ORE_MAGMA);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, NetherPlacements.SPRING_CLOSED);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLOOD_LAKE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLOOD_SPRING);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.NETHER_BONE_SPINE);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.FLESH_TENDON);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.HANGING_FLESH_TENDONS);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.POROUS_FLESH);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.PUS_BUBBLES);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.EYEBULB);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.HAIR);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 6299416)
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_NETHER_WASTES_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_ADDITIONS, 0.0111))
            )
         )
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_VISCERAL_HEAP))
         .specialEffects(new Builder().waterColor(4159204).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome witheredAbyss(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder spawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.ENDERMAN, 4, 4));
      spawnBuilder.addSpawn(MobCategory.MONSTER, 50, new SpawnerData(EntityTypes.WITHER_SKELETON, 1, 1));
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addCarver(Carvers.NETHER_CAVE);
      BiomeDefaultFeatures.addNetherDefaultOres(biomeBuilder);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.OBSIDIAN_SPLATTER);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLACKSTONE_SPINES);
      addFeature(biomeBuilder, Decoration.UNDERGROUND_DECORATION, BOPNetherPlacements.BLACKSTONE_BULBS);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.FOG_COLOR, 657169)
         .setAttribute(
            EnvironmentAttributes.AMBIENT_SOUNDS,
            new AmbientSounds(
               Optional.of(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP),
               Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD, 6000, 8, 2.0)),
               List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_CRIMSON_FOREST_ADDITIONS, 0.0111))
            )
         )
         .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(BOPSounds.MUSIC_BIOME_WITHERED_ABYSS))
         .specialEffects(new Builder().waterColor(4159204).grassColorOverride(3222582).foliageColorOverride(3222582).build())
         .mobSpawnSettings(spawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }
}
