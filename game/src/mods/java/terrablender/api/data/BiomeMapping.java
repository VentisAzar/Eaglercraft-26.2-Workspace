package terrablender.api.data;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.worldgen.RegionUtils;

public record BiomeMapping(ParameterPoint parameters, ResourceKey<Biome> biome) {
   public static final Codec<BiomeMapping> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ParameterPoint.CODEC.fieldOf("parameters").forGetter(BiomeMapping::parameters),
            ResourceKey.codec(Registries.BIOME).fieldOf("biome").forGetter(BiomeMapping::biome)
         )
         .apply(instance, BiomeMapping::new)
   );

   public static List<BiomeMapping> addBiomeSimilar(ResourceKey<Biome> similarVanillaBiome, ResourceKey<Biome> biome) {
      List<ParameterPoint> points = RegionUtils.getVanillaParameterPoints(similarVanillaBiome).stream().collect(ImmutableList.toImmutableList());
      return points.stream().map(point -> new BiomeMapping(point, biome)).collect(ImmutableList.toImmutableList());
   }
}
