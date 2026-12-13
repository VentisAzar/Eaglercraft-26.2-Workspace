package biomesoplenty.worldgen.feature.misc;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SmallDripleafFeature extends Feature<NoneFeatureConfiguration> {
   public SmallDripleafFeature(Codec<NoneFeatureConfiguration> deserializer) {
      super(deserializer);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
      WorldGenLevel world = featurePlaceContext.level();
      ChunkGenerator chunkGenerator = featurePlaceContext.chunkGenerator();
      RandomSource rand = featurePlaceContext.random();
      BlockPos pos = featurePlaceContext.origin();
      NoneFeatureConfiguration config = (NoneFeatureConfiguration)featurePlaceContext.config();
      int i = 0;

      for (int j = 0; j < 64; j++) {
         BlockPos blockpos = pos.offset(rand.nextInt(8) - rand.nextInt(8), rand.nextInt(4) - rand.nextInt(4), rand.nextInt(8) - rand.nextInt(8));
         if (world.getBlockState(blockpos).liquid() && world.getBlockState(blockpos.below()).is(BlockTags.SUPPORTS_VEGETATION)) {
            DoublePlantBlock.placeAt(
               world,
               (BlockState)Blocks.SMALL_DRIPLEAF.defaultBlockState().setValue(SmallDripleafBlock.FACING, Plane.HORIZONTAL.getRandomDirection(rand)),
               blockpos,
               2
            );
            i++;
         }
      }

      return i > 0;
   }
}
