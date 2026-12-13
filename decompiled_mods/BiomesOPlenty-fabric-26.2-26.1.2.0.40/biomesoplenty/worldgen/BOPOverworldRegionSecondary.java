package biomesoplenty.worldgen;

import biomesoplenty.biome.BOPSecondaryOverworldBiomeBuilder;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.ParameterPoint;
import terrablender.api.Region;
import terrablender.api.RegionType;

public class BOPOverworldRegionSecondary extends Region {
   public static final Identifier LOCATION = Identifier.fromNamespaceAndPath("biomesoplenty", "overworld_secondary");

   public BOPOverworldRegionSecondary(int weight) {
      super(LOCATION, RegionType.OVERWORLD, weight);
   }

   public void addBiomes(Registry<Biome> registry, Consumer<Pair<ParameterPoint, ResourceKey<Biome>>> mapper) {
      new BOPSecondaryOverworldBiomeBuilder().addBiomes(registry, mapper);
   }
}
