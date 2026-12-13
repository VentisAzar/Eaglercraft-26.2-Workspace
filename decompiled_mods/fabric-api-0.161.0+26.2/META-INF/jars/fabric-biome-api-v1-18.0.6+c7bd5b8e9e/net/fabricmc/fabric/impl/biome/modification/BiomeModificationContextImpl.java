package net.fabricmc.fabric.impl.biome.modification;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FeatureTags;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.EnvironmentAttributeMap.Builder;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.Biome.ClimateSettings;
import net.minecraft.world.level.biome.Biome.TemperatureModifier;
import net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier;
import net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

public class BiomeModificationContextImpl implements BiomeModificationContext {
   private final RegistryAccess registries;
   private final Biome biome;
   private final BiomeModificationContext.WeatherContext weather;
   private final BiomeModificationContext.AttributesContext attributes;
   private final BiomeModificationContext.EffectsContext effects;
   private final BiomeModificationContextImpl.GenerationSettingsContextImpl generationSettings;
   private final BiomeModificationContextImpl.SpawnSettingsContextImpl spawnSettings;

   public BiomeModificationContextImpl(RegistryAccess registries, Biome biome) {
      this.registries = registries;
      this.biome = biome;
      this.weather = new BiomeModificationContextImpl.WeatherContextImpl();
      this.attributes = new BiomeModificationContextImpl.AttributesContextImpl();
      this.effects = new BiomeModificationContextImpl.EffectsContextImpl();
      this.generationSettings = new BiomeModificationContextImpl.GenerationSettingsContextImpl();
      this.spawnSettings = new BiomeModificationContextImpl.SpawnSettingsContextImpl();
   }

   @Override
   public BiomeModificationContext.WeatherContext getWeather() {
      return this.weather;
   }

   @Override
   public BiomeModificationContext.AttributesContext getAttributes() {
      return this.attributes;
   }

   @Override
   public BiomeModificationContext.EffectsContext getEffects() {
      return this.effects;
   }

   @Override
   public BiomeModificationContext.GenerationSettingsContext getGenerationSettings() {
      return this.generationSettings;
   }

   @Override
   public BiomeModificationContext.MobSpawnSettingsContext getMobSpawnSettings() {
      return this.spawnSettings;
   }

   void freeze() {
      this.generationSettings.freeze();
      this.spawnSettings.freeze();
   }

   boolean shouldRebuildFeatures() {
      return this.generationSettings.rebuildFeatures;
   }

   private static <T> Reference<T> getHolder(Registry<T> registry, ResourceKey<T> key) {
      Reference<T> holder = (Reference<T>)registry.get(key).orElse(null);
      if (holder == null) {
         throw new IllegalArgumentException("Couldn't find holder for " + key);
      } else {
         return holder;
      }
   }

   private class AttributesContextImpl implements BiomeModificationContext.AttributesContext {
      @Override
      public void addAll(EnvironmentAttributeMap map) {
         Builder attributes = EnvironmentAttributeMap.builder().putAll(BiomeModificationContextImpl.this.biome.getAttributes());
         attributes.putAll(map);
         BiomeModificationContextImpl.this.biome.attributes = attributes.build();
      }

      @Override
      public <T> void set(EnvironmentAttribute<T> key, T value) {
         Builder attributes = EnvironmentAttributeMap.builder().putAll(BiomeModificationContextImpl.this.biome.getAttributes());
         attributes.set(key, value);
         BiomeModificationContextImpl.this.biome.attributes = attributes.build();
      }

      @Override
      public <T, M> void setModifier(EnvironmentAttribute<T> key, AttributeModifier<T, M> modifier, M value) {
         Builder attributes = EnvironmentAttributeMap.builder().putAll(BiomeModificationContextImpl.this.biome.getAttributes());
         attributes.modify(key, modifier, value);
         BiomeModificationContextImpl.this.biome.attributes = attributes.build();
      }
   }

   private class EffectsContextImpl implements BiomeModificationContext.EffectsContext {
      private final BiomeSpecialEffects effects = BiomeModificationContextImpl.this.biome.getSpecialEffects();

      @Override
      public void setFogColor(int color) {
         BiomeModificationContextImpl.this.attributes.set(EnvironmentAttributes.FOG_COLOR, color);
      }

      @Override
      public void setWaterColor(int color) {
         this.effects.waterColor = color;
      }

      @Override
      public void setWaterFogColor(int color) {
         BiomeModificationContextImpl.this.attributes.set(EnvironmentAttributes.WATER_FOG_COLOR, color);
      }

      @Override
      public void setSkyColor(int color) {
         BiomeModificationContextImpl.this.attributes.set(EnvironmentAttributes.SKY_COLOR, color);
      }

      @Override
      public void setFoliageColorOverride(Optional<Integer> color) {
         this.effects.foliageColorOverride = Objects.requireNonNull(color);
      }

      @Override
      public void setDryFoliageColorOverride(Optional<Integer> color) {
         this.effects.dryFoliageColorOverride = Objects.requireNonNull(color);
      }

      @Override
      public void setGrassColorOverride(Optional<Integer> color) {
         this.effects.grassColorOverride = Objects.requireNonNull(color);
      }

      @Override
      public void setGrassColorModifier(GrassColorModifier colorModifier) {
         this.effects.grassColorModifier = Objects.requireNonNull(colorModifier);
      }

      @Override
      public void setMusicVolume(float volume) {
         BiomeModificationContextImpl.this.attributes.set(EnvironmentAttributes.MUSIC_VOLUME, volume);
      }
   }

   private class GenerationSettingsContextImpl implements BiomeModificationContext.GenerationSettingsContext {
      private final Registry<ConfiguredWorldCarver<?>> carvers = BiomeModificationContextImpl.this.registries.lookupOrThrow(Registries.CONFIGURED_CARVER);
      private final Registry<PlacedFeature> features = BiomeModificationContextImpl.this.registries.lookupOrThrow(Registries.PLACED_FEATURE);
      private final BiomeGenerationSettings generationSettings = BiomeModificationContextImpl.this.biome.getGenerationSettings();
      boolean rebuildFeatures;

      GenerationSettingsContextImpl() {
         this.unfreezeFeatures();
         this.rebuildFeatures = false;
      }

      private void unfreezeFeatures() {
         this.generationSettings.features = new ArrayList(this.generationSettings.features);
      }

      public void freeze() {
         this.freezeFeatures();
         if (this.rebuildFeatures) {
            this.rebuildFlowerFeatures();
         }
      }

      private void freezeFeatures() {
         this.generationSettings.features = ImmutableList.copyOf(this.generationSettings.features);
         this.generationSettings.featureSet = Suppliers.memoize(
            () -> this.generationSettings.features.stream().flatMap(HolderSet::stream).map(Holder::value).collect(Collectors.toSet())
         );
      }

      private void rebuildFlowerFeatures() {
         this.generationSettings.boneMealFeatures = Suppliers.memoize(
            () -> this.generationSettings
               .features
               .stream()
               .<Holder>flatMap(HolderSet::stream)
               .flatMap(feature -> ((PlacedFeature)feature.value()).getFeatures())
               .filter(feature -> feature.is(FeatureTags.CAN_SPAWN_FROM_BONE_MEAL))
               .map(Holder::value)
               .collect(ImmutableList.toImmutableList())
         );
      }

      @Override
      public boolean removeFeature(Decoration step, ResourceKey<PlacedFeature> placedFeatureKey) {
         PlacedFeature placedFeature = (PlacedFeature)BiomeModificationContextImpl.getHolder(this.features, placedFeatureKey).value();
         int stepIndex = step.ordinal();
         List<HolderSet<PlacedFeature>> featureSteps = this.generationSettings.features;
         if (stepIndex >= featureSteps.size()) {
            return false;
         } else {
            HolderSet<PlacedFeature> featuresInStep = featureSteps.get(stepIndex);
            List<Holder<PlacedFeature>> features = new ArrayList<>(featuresInStep.stream().toList());
            if (features.removeIf(feature -> feature.value() == placedFeature)) {
               featureSteps.set(stepIndex, HolderSet.direct(features));
               this.rebuildFeatures = true;
               return true;
            } else {
               return false;
            }
         }
      }

      @Override
      public void addFeature(Decoration step, ResourceKey<PlacedFeature> entry) {
         List<HolderSet<PlacedFeature>> featureSteps = this.generationSettings.features;
         int index = step.ordinal();

         while (index >= featureSteps.size()) {
            featureSteps.add(HolderSet.direct(Collections.emptyList()));
         }

         Reference<PlacedFeature> feature = BiomeModificationContextImpl.getHolder(this.features, entry);
         if (!featureSteps.get(index).contains(feature)) {
            featureSteps.set(index, this.plus(featureSteps.get(index), feature));
            this.rebuildFeatures = true;
         }
      }

      @Override
      public void addCarver(ResourceKey<ConfiguredWorldCarver<?>> entry) {
         this.generationSettings.carvers = this.plus(this.generationSettings.carvers, BiomeModificationContextImpl.getHolder(this.carvers, entry));
      }

      @Override
      public boolean removeCarver(ResourceKey<ConfiguredWorldCarver<?>> carverKey) {
         ConfiguredWorldCarver<?> carver = (ConfiguredWorldCarver<?>)BiomeModificationContextImpl.getHolder(this.carvers, carverKey).value();
         List<Holder<ConfiguredWorldCarver<?>>> genCarvers = new ArrayList<>(this.generationSettings.carvers.stream().toList());
         if (genCarvers.removeIf(entry -> entry.value() == carver)) {
            this.generationSettings.carvers = HolderSet.direct(genCarvers);
            return true;
         } else {
            return false;
         }
      }

      private <T> HolderSet<T> plus(@Nullable HolderSet<T> values, Holder<T> holder) {
         if (values == null) {
            return HolderSet.direct(new Holder[]{holder});
         }

         List<Holder<T>> list = new ArrayList<>(values.stream().toList());
         list.add(holder);
         return HolderSet.direct(list);
      }
   }

   private class SpawnSettingsContextImpl implements BiomeModificationContext.MobSpawnSettingsContext {
      private final MobSpawnSettings spawnSettings = BiomeModificationContextImpl.this.biome.getMobSettings();
      private final EnumMap<MobCategory, List<Weighted<SpawnerData>>> fabricSpawners = new EnumMap<>(MobCategory.class);

      SpawnSettingsContextImpl() {
         this.unfreezeSpawners();
         this.unfreezeSpawnCost();
      }

      private void unfreezeSpawners() {
         this.fabricSpawners.clear();

         for (MobCategory mobCategory : MobCategory.values()) {
            WeightedList<SpawnerData> entries = (WeightedList<SpawnerData>)this.spawnSettings.spawners.get(mobCategory);
            if (entries != null) {
               this.fabricSpawners.put(mobCategory, new ArrayList<>(entries.unwrap()));
            } else {
               this.fabricSpawners.put(mobCategory, new ArrayList<>());
            }
         }
      }

      private void unfreezeSpawnCost() {
         this.spawnSettings.mobSpawnCosts = new HashMap(this.spawnSettings.mobSpawnCosts);
      }

      public void freeze() {
         this.freezeSpawners();
         this.freezeSpawnCosts();
      }

      private void freezeSpawners() {
         Map<MobCategory, WeightedList<SpawnerData>> spawners = new HashMap<>(this.spawnSettings.spawners);

         for (Entry<MobCategory, List<Weighted<SpawnerData>>> entry : this.fabricSpawners.entrySet()) {
            if (entry.getValue().isEmpty()) {
               spawners.put(entry.getKey(), WeightedList.of());
            } else {
               spawners.put(entry.getKey(), WeightedList.of(entry.getValue()));
            }
         }

         this.spawnSettings.spawners = ImmutableMap.copyOf(spawners);
      }

      private void freezeSpawnCosts() {
         this.spawnSettings.mobSpawnCosts = ImmutableMap.copyOf(this.spawnSettings.mobSpawnCosts);
      }

      @Override
      public void setCreatureGenerationProbability(float probability) {
         this.spawnSettings.creatureGenerationProbability = probability;
      }

      @Override
      public @UnmodifiableView List<Weighted<SpawnerData>> getMobs(MobCategory category) {
         Objects.requireNonNull(category);
         return Collections.unmodifiableList(this.fabricSpawners.get(category));
      }

      @Override
      public void addSpawn(MobCategory category, SpawnerData data, int weight) {
         Objects.requireNonNull(category);
         Objects.requireNonNull(data);
         this.fabricSpawners.get(category).add(new Weighted(data, weight));
      }

      @Override
      public boolean removeSpawns(BiPredicate<MobCategory, SpawnerData> predicate) {
         boolean anyRemoved = false;

         for (MobCategory group : MobCategory.values()) {
            if (this.fabricSpawners.get(group).removeIf(entry -> predicate.test(group, (SpawnerData)entry.value()))) {
               anyRemoved = true;
            }
         }

         return anyRemoved;
      }

      @Override
      public void addMobCharge(EntityType<?> entityType, double charge, double energyBudget) {
         Objects.requireNonNull(entityType);
         this.spawnSettings.mobSpawnCosts.put(entityType, new MobSpawnCost(energyBudget, charge));
      }

      @Override
      public void clearMobCharge(EntityType<?> entityType) {
         this.spawnSettings.mobSpawnCosts.remove(entityType);
      }
   }

   private class WeatherContextImpl implements BiomeModificationContext.WeatherContext {
      @Override
      public void setPrecipitation(boolean hasPrecipitation) {
         BiomeModificationContextImpl.this.biome.climateSettings = new ClimateSettings(
            hasPrecipitation,
            BiomeModificationContextImpl.this.biome.climateSettings.temperature(),
            BiomeModificationContextImpl.this.biome.climateSettings.temperatureModifier(),
            BiomeModificationContextImpl.this.biome.climateSettings.downfall()
         );
      }

      @Override
      public void setTemperature(float temperature) {
         BiomeModificationContextImpl.this.biome.climateSettings = new ClimateSettings(
            BiomeModificationContextImpl.this.biome.climateSettings.hasPrecipitation(),
            temperature,
            BiomeModificationContextImpl.this.biome.climateSettings.temperatureModifier(),
            BiomeModificationContextImpl.this.biome.climateSettings.downfall()
         );
      }

      @Override
      public void setTemperatureModifier(TemperatureModifier temperatureModifier) {
         BiomeModificationContextImpl.this.biome.climateSettings = new ClimateSettings(
            BiomeModificationContextImpl.this.biome.climateSettings.hasPrecipitation(),
            BiomeModificationContextImpl.this.biome.climateSettings.temperature(),
            Objects.requireNonNull(temperatureModifier),
            BiomeModificationContextImpl.this.biome.climateSettings.downfall()
         );
      }

      @Override
      public void setDownfall(float downfall) {
         BiomeModificationContextImpl.this.biome.climateSettings = new ClimateSettings(
            BiomeModificationContextImpl.this.biome.climateSettings.hasPrecipitation(),
            BiomeModificationContextImpl.this.biome.climateSettings.temperature(),
            BiomeModificationContextImpl.this.biome.climateSettings.temperatureModifier(),
            downfall
         );
      }
   }
}
