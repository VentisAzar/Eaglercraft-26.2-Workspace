package terrablender.api.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.api.Region;

public class DataDrivenRegion extends Region {
   public static final Codec<DataDrivenRegion> CODEC = RecordCodecBuilder.create(
      regionInstance -> regionInstance.group(RegionDefinition.CODEC.fieldOf("definition").forGetter(region -> region.definition))
         .apply(regionInstance, DataDrivenRegion::new)
   );
   private final RegionDefinition definition;

   public DataDrivenRegion(RegionDefinition regionDefinition) {
      super(regionDefinition);
      this.definition = regionDefinition;
   }

   @Override
   public void addBiomes(Registry<Biome> registry, Consumer<Pair<ParameterPoint, ResourceKey<Biome>>> mapper) {
      for (BiomeMapping mapping : this.definition.biomeMappings()) {
         if (this.definition.condition().test(mapping.biome(), mapping.parameters())) {
            mapper.accept(Pair.of(mapping.parameters(), mapping.biome()));
         }
      }
   }
}
