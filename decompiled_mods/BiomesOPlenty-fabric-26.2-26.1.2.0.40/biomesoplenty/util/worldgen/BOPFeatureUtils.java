package biomesoplenty.util.worldgen;

import biomesoplenty.worldgen.feature.BOPCaveFeatures;
import biomesoplenty.worldgen.feature.BOPEndFeatures;
import biomesoplenty.worldgen.feature.BOPMiscOverworldFeatures;
import biomesoplenty.worldgen.feature.BOPNetherFeatures;
import biomesoplenty.worldgen.feature.BOPTreeFeatures;
import biomesoplenty.worldgen.feature.BOPVegetationFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class BOPFeatureUtils {
   public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
      BOPCaveFeatures.bootstrap(context);
      BOPMiscOverworldFeatures.bootstrap(context);
      BOPNetherFeatures.bootstrap(context);
      BOPEndFeatures.bootstrap(context);
      BOPTreeFeatures.bootstrap(context);
      BOPVegetationFeatures.bootstrap(context);
   }

   public static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {
      return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }
}
