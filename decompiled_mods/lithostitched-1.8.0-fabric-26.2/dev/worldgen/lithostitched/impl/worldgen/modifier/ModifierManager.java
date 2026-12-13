package dev.worldgen.lithostitched.impl.worldgen.modifier;

import com.mojang.serialization.MapCodec;
import dev.worldgen.lithostitched.Lithostitched;
import dev.worldgen.lithostitched.api.event.AddWorldgenModifiersEvent;
import dev.worldgen.lithostitched.api.registry.LithostitchedRegistries;
import dev.worldgen.lithostitched.api.worldgen.modifier.WorldgenModifier;
import dev.worldgen.lithostitched.mixin.common.ChunkGeneratorAccessor;
import dev.worldgen.lithostitched.platform.LithostitchedPlatform;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.dimension.LevelStem;

public class ModifierManager {
   public static void applyModifiers(RegistryAccess registries, Registry<LevelStem> dimensions) {
      boolean recompileSortedFeatures = false;
      Map<Identifier, WorldgenModifier> modifiers = getAllModifiers(registries);

      for (Entry<Identifier, WorldgenModifier> entry : sortByPriority(modifiers)) {
         Lithostitched.debug("Applying modifier with id: {}", entry.getKey());
         entry.getValue().apply(registries);
         if (entry.getValue().shouldRecompileSortedFeatures()) {
            recompileSortedFeatures = true;
         }
      }

      if (recompileSortedFeatures) {
         for (LevelStem dimension : dimensions.stream().toList()) {
            ChunkGeneratorAccessor accessor = (ChunkGeneratorAccessor)dimension.generator();
            BiomeSource source = accessor.getBiomeSource();
            accessor.setFeaturesPerStep(
               LithostitchedPlatform.memoize(
                  () -> FeatureSorter.buildFeaturesPerStep(List.copyOf(source.possibleBiomes()), biome -> accessor.getGetter().apply(biome).features(), true)
               )
            );
         }
      }
   }

   static List<Entry<Identifier, WorldgenModifier>> sortByPriority(Map<Identifier, WorldgenModifier> modifiers) {
      return modifiers.entrySet().stream().sorted(Comparator.comparingInt(entry -> entry.getValue().priority())).toList();
   }

   public static Map<Identifier, WorldgenModifier> getAllModifiers(RegistryAccess registries) {
      Map<Identifier, WorldgenModifier> modifiers = new HashMap<>();
      registries.lookupOrThrow(LithostitchedRegistries.WORLDGEN_MODIFIER)
         .listElements()
         .forEach(holder -> modifiers.put(holder.key().identifier(), (WorldgenModifier)holder.value()));
      AddWorldgenModifiersEvent.EVENT.invoker().addModifiers(registries, (id, modifier) -> {
         if (!modifiers.containsKey(id)) {
            modifiers.put(id, modifier);
         }
      });
      return modifiers;
   }

   public static <T> List<Entry<Identifier, T>> getModifiersOfType(RegistryAccess registries, MapCodec<T> codec) {
      Map<Identifier, WorldgenModifier> modifiers = getAllModifiers(registries);
      return modifiers.entrySet()
         .stream()
         .filter(entry -> entry.getValue().codec().equals(codec))
         .map(entry -> Map.entry(entry.getKey(), (T)entry.getValue()))
         .toList();
   }
}
