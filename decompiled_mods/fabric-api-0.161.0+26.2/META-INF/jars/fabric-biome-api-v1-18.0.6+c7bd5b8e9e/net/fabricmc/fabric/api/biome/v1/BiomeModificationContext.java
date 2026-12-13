package net.fabricmc.fabric.api.biome.v1;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiPredicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributeMap.Builder;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome.TemperatureModifier;
import net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.UnmodifiableView;

public interface BiomeModificationContext {
   BiomeModificationContext.WeatherContext getWeather();

   BiomeModificationContext.AttributesContext getAttributes();

   BiomeModificationContext.EffectsContext getEffects();

   BiomeModificationContext.GenerationSettingsContext getGenerationSettings();

   BiomeModificationContext.MobSpawnSettingsContext getMobSpawnSettings();

   interface AttributesContext {
      void addAll(EnvironmentAttributeMap var1);

      default void addAll(Builder map) {
         this.addAll(map.build());
      }

      <T> void set(EnvironmentAttribute<T> var1, T var2);

      <T, M> void setModifier(EnvironmentAttribute<T> var1, AttributeModifier<T, M> var2, M var3);
   }

   interface EffectsContext {
      @Deprecated
      void setFogColor(int var1);

      void setWaterColor(int var1);

      @Deprecated
      void setWaterFogColor(int var1);

      @Deprecated
      void setSkyColor(int var1);

      void setFoliageColorOverride(Optional<Integer> var1);

      default void setFoliageColorOverride(int color) {
         this.setFoliageColorOverride(Optional.of(color));
      }

      default void setFoliageColorOverride(OptionalInt color) {
         color.ifPresentOrElse(this::setFoliageColorOverride, this::clearFoliageColorOverride);
      }

      default void clearFoliageColorOverride() {
         this.setFoliageColorOverride(Optional.empty());
      }

      void setDryFoliageColorOverride(Optional<Integer> var1);

      default void setDryFoliageColorOverride(int color) {
         this.setDryFoliageColorOverride(Optional.of(color));
      }

      default void setDryFoliageColorOverride(OptionalInt color) {
         color.ifPresentOrElse(this::setDryFoliageColorOverride, this::clearDryFoliageColorOverride);
      }

      default void clearDryFoliageColorOverride() {
         this.setDryFoliageColorOverride(Optional.empty());
      }

      void setGrassColorOverride(Optional<Integer> var1);

      default void setGrassColorOverride(int color) {
         this.setGrassColorOverride(Optional.of(color));
      }

      default void setGrassColorOverride(OptionalInt color) {
         color.ifPresentOrElse(this::setGrassColorOverride, this::clearGrassColorOverride);
      }

      default void clearGrassColorOverride() {
         this.setGrassColorOverride(Optional.empty());
      }

      void setGrassColorModifier(GrassColorModifier var1);

      @Deprecated
      void setMusicVolume(float var1);
   }

   interface GenerationSettingsContext {
      boolean removeFeature(Decoration var1, ResourceKey<PlacedFeature> var2);

      default boolean removeFeature(ResourceKey<PlacedFeature> placedFeatureKey) {
         boolean anyFound = false;

         for (Decoration step : Decoration.values()) {
            if (this.removeFeature(step, placedFeatureKey)) {
               anyFound = true;
            }
         }

         return anyFound;
      }

      void addFeature(Decoration var1, ResourceKey<PlacedFeature> var2);

      void addCarver(ResourceKey<ConfiguredWorldCarver<?>> var1);

      boolean removeCarver(ResourceKey<ConfiguredWorldCarver<?>> var1);
   }

   interface MobSpawnSettingsContext {
      void setCreatureGenerationProbability(float var1);

      @UnmodifiableView List<Weighted<SpawnerData>> getMobs(MobCategory var1);

      void addSpawn(MobCategory var1, SpawnerData var2, int var3);

      boolean removeSpawns(BiPredicate<MobCategory, SpawnerData> var1);

      default boolean removeSpawnsOfEntityType(EntityType<?> entityType) {
         return this.removeSpawns((category, spawnEntry) -> spawnEntry.type() == entityType);
      }

      default void clearSpawns(MobCategory category) {
         this.removeSpawns((mobCategory, spawnEntry) -> mobCategory == category);
      }

      default void clearSpawns() {
         this.removeSpawns((mobCategory, spawnEntry) -> true);
      }

      void addMobCharge(EntityType<?> var1, double var2, double var4);

      void clearMobCharge(EntityType<?> var1);
   }

   interface WeatherContext {
      void setPrecipitation(boolean var1);

      void setTemperature(float var1);

      void setTemperatureModifier(TemperatureModifier var1);

      void setDownfall(float var1);
   }
}
