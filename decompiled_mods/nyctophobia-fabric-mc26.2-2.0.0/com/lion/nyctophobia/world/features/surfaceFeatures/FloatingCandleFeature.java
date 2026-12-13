package com.lion.nyctophobia.world.features.surfaceFeatures;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FloatingCandleFeature extends Feature<NoneFeatureConfiguration> {
   private static final int CLUSTER_MIN = 2;
   private static final int CLUSTER_EXTRA = 4;
   private static final int SPREAD = 6;
   private static final int HOVER_MIN = 2;
   private static final int HOVER_EXTRA = 4;

   public FloatingCandleFeature(Codec<NoneFeatureConfiguration> configCodec) {
      super(configCodec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      BlockPos origin = context.origin();
      RandomSource random = context.random();
      MutableBlockPos mutable = new MutableBlockPos();
      boolean placedAny = false;
      int flames = 2 + random.nextInt(4);

      for (int i = 0; i < flames; i++) {
         int x = origin.getX() + random.nextInt(6) - random.nextInt(6);
         int z = origin.getZ() + random.nextInt(6) - random.nextInt(6);
         int surface = world.getHeight(Types.WORLD_SURFACE_WG, x, z);
         mutable.set(x, surface + 2 + random.nextInt(4), z);
         if (world.getBlockState(mutable).isAir() && world.getBlockState(mutable.below()).isAir()) {
            world.setBlock(
               mutable,
               (BlockState)((BlockState)Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, candleCount(random)))
                  .setValue(BlockStateProperties.LIT, true),
               2
            );
            placedAny = true;
         }
      }

      return placedAny;
   }

   private static int candleCount(RandomSource random) {
      int roll = random.nextInt(15);
      if (roll < 8) {
         return 1;
      } else if (roll < 12) {
         return 2;
      } else {
         return roll < 14 ? 3 : 4;
      }
   }
}
