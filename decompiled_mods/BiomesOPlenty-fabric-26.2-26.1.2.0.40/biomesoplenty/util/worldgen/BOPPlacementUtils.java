package biomesoplenty.util.worldgen;

import biomesoplenty.worldgen.placement.BOPCavePlacements;
import biomesoplenty.worldgen.placement.BOPEndPlacements;
import biomesoplenty.worldgen.placement.BOPMiscOverworldPlacements;
import biomesoplenty.worldgen.placement.BOPNetherPlacements;
import biomesoplenty.worldgen.placement.BOPTreePlacements;
import biomesoplenty.worldgen.placement.BOPVegetationPlacements;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class BOPPlacementUtils {
   public static void bootstrap(BootstrapContext<PlacedFeature> context) {
      BOPCavePlacements.bootstrap(context);
      BOPMiscOverworldPlacements.bootstrap(context);
      BOPNetherPlacements.bootstrap(context);
      BOPEndPlacements.bootstrap(context);
      BOPTreePlacements.bootstrap(context);
      BOPVegetationPlacements.bootstrap(context);
   }

   public static ResourceKey<PlacedFeature> createKey(String name) {
      return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }
}
