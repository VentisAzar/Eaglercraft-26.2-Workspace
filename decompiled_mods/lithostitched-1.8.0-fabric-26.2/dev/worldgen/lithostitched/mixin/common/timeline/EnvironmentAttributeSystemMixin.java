package dev.worldgen.lithostitched.mixin.common.timeline;

import dev.worldgen.lithostitched.duck.AttributeLayerBuilderDuck;
import dev.worldgen.lithostitched.impl.duck.BiomeTimelineDuck;
import dev.worldgen.lithostitched.impl.duck.BiomeWeightingDuck;
import it.unimi.dsi.fastutil.objects.Reference2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap.Entry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.LerpFunction;
import net.minecraft.world.attribute.EnvironmentAttributeLayer.TimeBased;
import net.minecraft.world.attribute.EnvironmentAttributeSystem.Builder;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.timeline.Timeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnvironmentAttributeSystem.class)
public class EnvironmentAttributeSystemMixin {
   @Inject(method = "addDefaultLayers", at = @At("TAIL"))
   private static void addBiomeTimelines(Builder builder, Level level, CallbackInfo ci) {
      Registry<Biome> biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
      BiomeManager biomeManager = level.getBiomeManager();
      Stream<EnvironmentAttribute<?>> attributesProvidedByBiomeTimelines = biomes.listElements()
         .flatMap(
            biome -> BiomeTimelineDuck.cast((Biome)biome.value())
               .lithostitched$getTimelines()
               .stream()
               .flatMap(timeline -> ((Timeline)timeline.value()).attributes().stream())
         )
         .distinct();
      attributesProvidedByBiomeTimelines.forEach(attribute -> addBiomeTimelineLayerForAttribute(builder, attribute, biomes, biomeManager, level.clockManager()));
   }

   @Unique
   private static <Value> void addBiomeTimelineLayerForAttribute(
      Builder builder, EnvironmentAttribute<Value> attribute, Registry<Biome> biomes, BiomeManager biomeManager, ClockManager clockManager
   ) {
      Map<Holder<Biome>, List<TimeBased<Value>>> trackSamplersByBiome = new HashMap<>();

      for (Holder<Biome> biome : biomes.asHolderIdMap()) {
         List<TimeBased<Value>> trackSamplers = new ArrayList<>();

         for (Holder<Timeline> timeline : BiomeTimelineDuck.cast((Biome)biome.value()).lithostitched$getTimelines()) {
            trackSamplers.add(((Timeline)timeline.value()).createTrackSampler(attribute, clockManager));
         }

         trackSamplersByBiome.put(biome, trackSamplers);
      }

      ((AttributeLayerBuilderDuck)builder).addPositionalTimeBasedLayer(attribute, (baseValue, cacheTickId, pos, biomeWeights) -> {
         if (biomeWeights != null && attribute.isSpatiallyInterpolated()) {
            Reference2DoubleArrayMap<Holder<Biome>> weightsByBiome = ((BiomeWeightingDuck)biomeWeights).lithostitched$getWeights();
            if (weightsByBiome.isEmpty()) {
               return baseValue;
            }

            if (weightsByBiome.size() == 1) {
               Holder<Biome> biomex = (Holder<Biome>)weightsByBiome.keySet().iterator().next();
               Value value = (Value)baseValue;

               for (TimeBased<Value> trackSampler : trackSamplersByBiome.getOrDefault(biomex, List.of())) {
                  value = (Value)trackSampler.applyTimeBased(value, cacheTickId);
               }

               return value;
            } else {
               LerpFunction<Value> lerp = attribute.type().spatialLerp();
               Value resultValue = null;
               double accumulatedWeight = 0.0;
               Iterator i$ = Reference2DoubleMaps.fastIterable(weightsByBiome).iterator();

               while (i$.hasNext()) {
                  Entry<Holder<Biome>> entry = (Entry<Holder<Biome>>)i$.next();
                  Value sourceValue = (Value)baseValue;

                  for (TimeBased<Value> trackSampler : trackSamplersByBiome.getOrDefault(entry.getKey(), List.of())) {
                     sourceValue = (Value)trackSampler.applyTimeBased(sourceValue, cacheTickId);
                  }

                  double sourceWeight = entry.getDoubleValue();
                  accumulatedWeight += sourceWeight;
                  if (resultValue == null) {
                     resultValue = sourceValue;
                  } else {
                     float relativeFraction = (float)(sourceWeight / accumulatedWeight);
                     resultValue = (Value)lerp.apply(relativeFraction, resultValue, sourceValue);
                  }
               }

               return Objects.requireNonNull(resultValue);
            }
         } else {
            Holder<Biome> biomexx = biomeManager.getNoiseBiomeAtPosition(pos.x, pos.y, pos.z);
            Value value = (Value)baseValue;

            for (TimeBased<Value> trackSampler : trackSamplersByBiome.getOrDefault(biomexx, List.of())) {
               value = (Value)trackSampler.applyTimeBased(value, cacheTickId);
            }

            return value;
         }
      });
   }
}
