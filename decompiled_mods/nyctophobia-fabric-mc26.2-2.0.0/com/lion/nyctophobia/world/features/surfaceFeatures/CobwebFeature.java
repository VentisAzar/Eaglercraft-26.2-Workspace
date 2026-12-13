package com.lion.nyctophobia.world.features.surfaceFeatures;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CobwebFeature extends Feature<NoneFeatureConfiguration> {
   public CobwebFeature(Codec<NoneFeatureConfiguration> configCodec) {
      super(configCodec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      BlockPos blockPos = context.origin();
      RandomSource random = context.random();
      context.config();
      MutableBlockPos mutable = new MutableBlockPos().set(blockPos);

      for (int i = 64; i < world.getHeight(); i++) {
         mutable.set(blockPos);
         mutable.move(random.nextInt(10) - random.nextInt(10), 0, random.nextInt(10) - random.nextInt(10));
         mutable.setY(i);
         if (world.getBlockState(mutable).is(Blocks.SPRUCE_LEAVES)
            && world.getBlockState(mutable.below()).isAir()
            && random.nextBoolean()
            && FeatureHelper.isCorrectBiome((ResourceKey<Biome>)world.getBiome(mutable).unwrapKey().get())) {
            world.setBlock(mutable.below(), Blocks.COBWEB.defaultBlockState(), 2);
            break;
         }
      }

      return true;
   }
}
