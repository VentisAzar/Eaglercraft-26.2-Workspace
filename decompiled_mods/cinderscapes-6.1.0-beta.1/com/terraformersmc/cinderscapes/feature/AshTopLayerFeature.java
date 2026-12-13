package com.terraformersmc.cinderscapes.feature;

import com.google.common.base.Suppliers;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import com.terraformersmc.cinderscapes.init.CinderscapesPlacedFeatures;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AshTopLayerFeature extends Feature<NoneFeatureConfiguration> {
   public AshTopLayerFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   public boolean place(NoneFeatureConfiguration config, WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos pos) {
      return this.place(new FeaturePlaceContext(Optional.empty(), level, chunkGenerator, random, pos, config));
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel level = context.level();
      BlockPos origin = context.origin();
      MutableBlockPos pos = new MutableBlockPos();
      MutableBlockPos posBelow = new MutableBlockPos();

      for (int offsetX = 0; offsetX < 16; offsetX++) {
         for (int offsetZ = 0; offsetZ < 16; offsetZ++) {
            int x = origin.getX() + offsetX;
            int z = origin.getZ() + offsetZ;
            int topY = level.getHeight(Types.MOTION_BLOCKING, x, z);
            pos.set(x, topY, z);
            posBelow.set(x, topY - 1, z);

            for (; pos.getY() > level.getMinY(); posBelow.setY(pos.getY() - 1)) {
               if (level.ensureCanWrite(pos)
                  && level.isEmptyBlock(pos)
                  && level.getBlockState(posBelow).isFaceSturdy(level, posBelow, Direction.UP)
                  && getValidBiomes(level).contains(level.getBiome(pos).value())) {
                  level.setBlock(pos, CinderscapesBlocks.ASH.defaultBlockState(), 2);
                  pos.setY(pos.getY() - 2);
               } else {
                  pos.setY(pos.getY() - 1);
               }
            }
         }
      }

      return true;
   }

   private static Set<Biome> getValidBiomes(WorldGenLevel level) {
      return (Set<Biome>)Suppliers.memoize(
            () -> level.registryAccess()
               .lookupOrThrow(Registries.BIOME)
               .stream()
               .filter(
                  biome -> biome.getGenerationSettings()
                     .hasFeature(
                        (PlacedFeature)level.registryAccess()
                           .lookupOrThrow(Registries.PLACED_FEATURE)
                           .getValueOrThrow(CinderscapesPlacedFeatures.ASH_TOP_LAYER)
                     )
               )
               .collect(Collectors.toSet())
         )
         .get();
   }
}
