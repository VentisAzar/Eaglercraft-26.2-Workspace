package biomesoplenty.biome;

import biomesoplenty.init.ModParticles;
import biomesoplenty.worldgen.placement.BOPEndPlacements;
import biomesoplenty.worldgen.placement.BOPVegetationPlacements;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.placement.EndPlacements;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.BiomeBuilder;
import net.minecraft.world.level.biome.BiomeSpecialEffects.Builder;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPEndBiomes {
   private static BiomeBuilder baseBiome() {
      return new BiomeBuilder().hasPrecipitation(false).temperature(0.5F).downfall(0.5F).specialEffects(new Builder().waterColor(4159204).build());
   }

   public static Biome endWilds(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder mobSpawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.TREES_END_WILDS);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.FLOWER_END_WILDS);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.PATCH_ENDERPHYTES);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.LUMALOOP);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ModParticles.END_SPORE, 0.005F))
         .specialEffects(new Builder().grassColorOverride(15381341).foliageColorOverride(15381341).waterColor(4159204).build())
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endReef(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder mobSpawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.JAGGED_SANDSTONE);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.TIDEPOOL);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.DEAD_CORAL);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.DEAD_CORAL_PATCH);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.BARNACLES);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.WISPJELLY);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPVegetationPlacements.PATCH_DEAD_GRASS);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 4409673)
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ModParticles.WISP_BUBBLE, 0.001F))
         .specialEffects(new Builder().grassColorOverride(15073276).foliageColorOverride(15073276).waterColor(15073276).build())
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endMycosis(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder mobSpawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      return baseBiome()
         .specialEffects(new Builder().waterColor(4159204).build())
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endFlats(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder mobSpawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.ENDSCRAPER);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, 4813156)
         .specialEffects(new Builder().waterColor(6728055).build())
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }

   public static Biome endCorruption(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
      net.minecraft.world.level.biome.MobSpawnSettings.Builder mobSpawnBuilder = new net.minecraft.world.level.biome.MobSpawnSettings.Builder();
      net.minecraft.world.level.biome.BiomeGenerationSettings.Builder biomeBuilder = new net.minecraft.world.level.biome.BiomeGenerationSettings.Builder(
         placedFeatureGetter, carverGetter
      );
      biomeBuilder.addFeature(Decoration.SURFACE_STRUCTURES, EndPlacements.END_GATEWAY_RETURN);
      biomeBuilder.addFeature(Decoration.LOCAL_MODIFICATIONS, BOPEndPlacements.ANOMALY);
      biomeBuilder.addFeature(Decoration.LAKES, BOPEndPlacements.LIQUID_NULL_LAKE);
      biomeBuilder.addFeature(Decoration.FLUID_SPRINGS, BOPEndPlacements.LIQUID_NULL_SPRING);
      biomeBuilder.addFeature(Decoration.UNDERGROUND_DECORATION, BOPEndPlacements.MONOLITH);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.TREES_END_CORRUPTION);
      biomeBuilder.addFeature(Decoration.VEGETAL_DECORATION, BOPEndPlacements.PATCH_NULL_PLANTS);
      return baseBiome()
         .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ModParticles.BINARY, 3.75E-4F))
         .specialEffects(new Builder().grassColorOverride(8174955).foliageColorOverride(4764952).waterColor(4159204).build())
         .mobSpawnSettings(mobSpawnBuilder.build())
         .generationSettings(biomeBuilder.build())
         .build();
   }
}
