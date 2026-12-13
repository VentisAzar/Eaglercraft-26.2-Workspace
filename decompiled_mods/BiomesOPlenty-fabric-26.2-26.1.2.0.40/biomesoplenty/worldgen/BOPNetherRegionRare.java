package biomesoplenty.worldgen;

import biomesoplenty.api.biome.BOPBiomes;
import biomesoplenty.util.biome.BiomeUtil;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate.Parameter;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.api.Region;
import terrablender.api.RegionType;

public class BOPNetherRegionRare extends Region {
   public static final Identifier LOCATION = Identifier.fromNamespaceAndPath("biomesoplenty", "nether_rare");

   public BOPNetherRegionRare(int weight) {
      super(LOCATION, RegionType.NETHER, weight);
   }

   public void addBiomes(Registry<Biome> registry, Consumer<Pair<ParameterPoint, ResourceKey<Biome>>> mapper) {
      this.addBiome(
         mapper,
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         0.0F,
         BiomeUtil.biomeOrFallback(registry, BOPBiomes.WITHERED_ABYSS, Biomes.NETHER_WASTES)
      );
      this.addBiome(
         mapper,
         Parameter.point(0.0F),
         Parameter.point(-0.5F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         0.0F,
         BiomeUtil.biomeOrFallback(registry, BOPBiomes.CRYSTALLINE_CHASM, Biomes.SOUL_SAND_VALLEY)
      );
      this.addBiome(
         mapper,
         Parameter.point(0.4F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         0.0F,
         BiomeUtil.biomeOrFallback(registry, BOPBiomes.UNDERGROWTH, Biomes.CRIMSON_FOREST)
      );
      this.addBiome(
         mapper,
         Parameter.point(0.0F),
         Parameter.point(0.5F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         0.375F,
         BiomeUtil.biomeOrFallback(registry, BOPBiomes.VISCERAL_HEAP, Biomes.WARPED_FOREST)
      );
      this.addBiome(
         mapper,
         Parameter.point(-0.5F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         Parameter.point(0.0F),
         0.175F,
         BiomeUtil.biomeOrFallback(registry, BOPBiomes.ERUPTING_INFERNO, Biomes.BASALT_DELTAS)
      );
   }
}
