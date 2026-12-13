package dev.architectury.registry.level.biome.fabric;

import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import dev.architectury.hooks.level.biome.BiomeHooks;
import dev.architectury.hooks.level.biome.BiomeProperties;
import dev.architectury.hooks.level.biome.ClimateProperties;
import dev.architectury.hooks.level.biome.EffectsProperties;
import dev.architectury.hooks.level.biome.GenerationProperties;
import dev.architectury.hooks.level.biome.SpawnProperties;
import dev.architectury.registry.level.biome.BiomeModifications;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModification;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext.EffectsContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext.GenerationSettingsContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext.MobSpawnSettingsContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext.WeatherContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.TemperatureModifier;
import net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier;
import net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

public class BiomeModificationsImpl {
   private static final Identifier FABRIC_MODIFICATION = Identifier.fromNamespaceAndPath("architectury", "fabric_modification");
   private static final List<Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>>> ADDITIONS = Lists.newArrayList();
   private static final List<Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>>> POST_PROCESSING = Lists.newArrayList();
   private static final List<Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>>> REMOVALS = Lists.newArrayList();
   private static final List<Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>>> REPLACEMENTS = Lists.newArrayList();

   public static void addProperties(
      Predicate<BiomeModifications.BiomeContext> predicate, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable> modifier
   ) {
      ADDITIONS.add(Pair.of(predicate, modifier));
   }

   public static void postProcessProperties(
      Predicate<BiomeModifications.BiomeContext> predicate, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable> modifier
   ) {
      POST_PROCESSING.add(Pair.of(predicate, modifier));
   }

   public static void removeProperties(
      Predicate<BiomeModifications.BiomeContext> predicate, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable> modifier
   ) {
      REMOVALS.add(Pair.of(predicate, modifier));
   }

   public static void replaceProperties(
      Predicate<BiomeModifications.BiomeContext> predicate, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable> modifier
   ) {
      REPLACEMENTS.add(Pair.of(predicate, modifier));
   }

   private static void registerModification(
      BiomeModification modification,
      ModificationPhase phase,
      List<Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>>> list
   ) {
      modification.add(phase, Predicates.alwaysTrue(), (biomeSelectionContext, biomeModificationContext) -> {
         BiomeModifications.BiomeContext biomeContext = wrapSelectionContext(biomeSelectionContext);
         BiomeProperties.Mutable mutableBiome = wrapMutableBiome(biomeSelectionContext.getBiome(), biomeModificationContext);

         for (Pair<Predicate<BiomeModifications.BiomeContext>, BiConsumer<BiomeModifications.BiomeContext, BiomeProperties.Mutable>> pair : list) {
            if (((Predicate)pair.getLeft()).test(biomeContext)) {
               ((BiConsumer)pair.getRight()).accept(biomeContext, mutableBiome);
            }
         }
      });
   }

   private static BiomeModifications.BiomeContext wrapSelectionContext(final BiomeSelectionContext context) {
      return new BiomeModifications.BiomeContext() {
         BiomeProperties properties = BiomeHooks.getBiomeProperties(context.getBiome());

         @Override
         public Optional<Identifier> getKey() {
            return Optional.ofNullable(context.getBiomeKey().identifier());
         }

         @Override
         public BiomeProperties getProperties() {
            return this.properties;
         }

         @Override
         public boolean hasTag(TagKey<Biome> tag) {
            return context.hasTag(tag);
         }
      };
   }

   private static BiomeProperties.Mutable wrapMutableBiome(Biome biome, BiomeModificationContext context) {
      return new BiomeHooks.MutableBiomeWrapped(
         biome,
         wrapWeather(biome, context.getWeather()),
         wrapEffects(biome, context.getEffects()),
         new BiomeModificationsImpl.MutableGenerationProperties(biome, context.getGenerationSettings()),
         new BiomeModificationsImpl.MutableSpawnProperties(biome, context.getMobSpawnSettings())
      ) {};
   }

   private static ClimateProperties.Mutable wrapWeather(Biome biome, final WeatherContext context) {
      return new BiomeHooks.ClimateWrapped(biome) {
         @Override
         public ClimateProperties.Mutable setHasPrecipitation(boolean hasPrecipitation) {
            context.setPrecipitation(hasPrecipitation);
            return this;
         }

         @Override
         public ClimateProperties.Mutable setTemperature(float temperature) {
            context.setTemperature(temperature);
            return this;
         }

         @Override
         public ClimateProperties.Mutable setTemperatureModifier(TemperatureModifier temperatureModifier) {
            context.setTemperatureModifier(temperatureModifier);
            return this;
         }

         @Override
         public ClimateProperties.Mutable setDownfall(float downfall) {
            context.setDownfall(downfall);
            return this;
         }
      };
   }

   private static EffectsProperties.Mutable wrapEffects(Biome biome, final EffectsContext context) {
      return new BiomeHooks.EffectsWrapped(biome) {
         @Override
         public EffectsProperties.Mutable setWaterColor(int color) {
            context.setWaterColor(color);
            return this;
         }

         @Override
         public EffectsProperties.Mutable setFoliageColorOverride(@Nullable Integer colorOverride) {
            context.setFoliageColorOverride(Optional.ofNullable(colorOverride));
            return this;
         }

         @Override
         public EffectsProperties.Mutable setDryFoliageColorOverride(@Nullable Integer colorOverride) {
            context.setDryFoliageColorOverride(Optional.ofNullable(colorOverride));
            return this;
         }

         @Override
         public EffectsProperties.Mutable setGrassColorOverride(@Nullable Integer colorOverride) {
            context.setGrassColorOverride(Optional.ofNullable(colorOverride));
            return this;
         }

         @Override
         public EffectsProperties.Mutable setGrassColorModifier(GrassColorModifier modifier) {
            context.setGrassColorModifier(modifier);
            return this;
         }
      };
   }

   static {
      BiomeModification modification = net.fabricmc.fabric.api.biome.v1.BiomeModifications.create(FABRIC_MODIFICATION);
      registerModification(modification, ModificationPhase.ADDITIONS, ADDITIONS);
      registerModification(modification, ModificationPhase.POST_PROCESSING, POST_PROCESSING);
      registerModification(modification, ModificationPhase.REMOVALS, REMOVALS);
      registerModification(modification, ModificationPhase.REPLACEMENTS, REPLACEMENTS);
   }

   private static class MutableGenerationProperties extends BiomeHooks.GenerationSettingsWrapped implements GenerationProperties.Mutable {
      protected final GenerationSettingsContext context;

      public MutableGenerationProperties(Biome biome, GenerationSettingsContext context) {
         super(biome);
         this.context = context;
      }

      @Override
      public GenerationProperties.Mutable addFeature(Decoration decoration, Holder<PlacedFeature> feature) {
         Either<ResourceKey<PlacedFeature>, PlacedFeature> unwrap = feature.unwrap();
         if (unwrap.left().isPresent()) {
            this.context.addFeature(decoration, (ResourceKey)unwrap.left().get());
            return this;
         } else {
            throw new UnsupportedOperationException("Cannot add a feature that is not registered: " + unwrap.right().orElseThrow());
         }
      }

      @Override
      public GenerationProperties.Mutable addFeature(Decoration decoration, ResourceKey<PlacedFeature> feature) {
         this.context.addFeature(decoration, feature);
         return this;
      }

      @Override
      public GenerationProperties.Mutable addCarver(Holder<ConfiguredWorldCarver<?>> feature) {
         Either<ResourceKey<ConfiguredWorldCarver<?>>, ConfiguredWorldCarver<?>> unwrap = feature.unwrap();
         if (unwrap.left().isPresent()) {
            this.context.addCarver((ResourceKey)unwrap.left().get());
            return this;
         } else {
            throw new UnsupportedOperationException("Cannot add a carver that is not registered: " + unwrap.right().orElseThrow());
         }
      }

      @Override
      public GenerationProperties.Mutable addCarver(ResourceKey<ConfiguredWorldCarver<?>> feature) {
         this.context.addCarver(feature);
         return this;
      }

      @Override
      public GenerationProperties.Mutable removeFeature(Decoration decoration, ResourceKey<PlacedFeature> feature) {
         this.context.removeFeature(decoration, feature);
         return this;
      }

      @Override
      public GenerationProperties.Mutable removeCarver(ResourceKey<ConfiguredWorldCarver<?>> feature) {
         this.context.removeCarver(feature);
         return this;
      }
   }

   private static class MutableSpawnProperties extends BiomeHooks.SpawnSettingsWrapped implements SpawnProperties.Mutable {
      protected final MobSpawnSettingsContext context;

      public MutableSpawnProperties(Biome biome, MobSpawnSettingsContext context) {
         super(biome);
         this.context = context;
      }

      @Override
      public SpawnProperties.Mutable setCreatureProbability(float probability) {
         this.context.setCreatureGenerationProbability(probability);
         return this;
      }

      @Override
      public SpawnProperties.Mutable addSpawn(MobCategory category, SpawnerData data, int weight) {
         this.context.addSpawn(category, data, weight);
         return this;
      }

      @Override
      public boolean removeSpawns(BiPredicate<MobCategory, SpawnerData> predicate) {
         return this.context.removeSpawns(predicate);
      }

      @Override
      public SpawnProperties.Mutable setSpawnCost(EntityType<?> entityType, MobSpawnCost cost) {
         this.context.addMobCharge(entityType, cost.charge(), cost.energyBudget());
         return this;
      }

      @Override
      public SpawnProperties.Mutable setSpawnCost(EntityType<?> entityType, double charge, double energyBudget) {
         this.context.addMobCharge(entityType, charge, energyBudget);
         return this;
      }

      @Override
      public SpawnProperties.Mutable clearSpawnCost(EntityType<?> entityType) {
         this.context.clearMobCharge(entityType);
         return this;
      }
   }
}
