package dev.architectury.hooks.level.biome;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.ApiStatus.Experimental;

public interface GenerationProperties {
   Iterable<Holder<ConfiguredWorldCarver<?>>> getCarvers();

   Iterable<Holder<PlacedFeature>> getFeatures(Decoration var1);

   List<Iterable<Holder<PlacedFeature>>> getFeatures();

   interface Mutable extends GenerationProperties {
      GenerationProperties.Mutable addFeature(Decoration var1, Holder<PlacedFeature> var2);

      @Experimental
      GenerationProperties.Mutable addFeature(Decoration var1, ResourceKey<PlacedFeature> var2);

      GenerationProperties.Mutable addCarver(Holder<ConfiguredWorldCarver<?>> var1);

      @Experimental
      GenerationProperties.Mutable addCarver(ResourceKey<ConfiguredWorldCarver<?>> var1);

      GenerationProperties.Mutable removeFeature(Decoration var1, ResourceKey<PlacedFeature> var2);

      GenerationProperties.Mutable removeCarver(ResourceKey<ConfiguredWorldCarver<?>> var1);
   }
}
