package biomesoplenty.worldgen.feature.misc;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.init.ModTags;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.CoralMushroomFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class DeadCoralMushroomFeature extends CoralMushroomFeature {
   public DeadCoralMushroomFeature(Codec<NoneFeatureConfiguration> $$0) {
      super($$0);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> $$0) {
      RandomSource $$1 = $$0.random();
      WorldGenLevel $$2 = $$0.level();
      BlockPos $$3 = $$0.origin();
      Optional<Block> $$4 = BuiltInRegistries.BLOCK.get(ModTags.Blocks.DEAD_CORAL_BLOCKS).flatMap($$1xx -> $$1xx.getRandomElement($$1)).map(Holder::value);
      return $$4.isEmpty() ? false : this.placeFeature($$2, $$1, $$3, $$4.get().defaultBlockState());
   }

   protected boolean placeCoralBlock(LevelAccessor $$0, RandomSource $$1, BlockPos $$2, BlockState $$3) {
      BlockPos $$4 = $$2.above();
      BlockState $$5 = $$0.getBlockState($$2);
      if (($$5.isAir() || $$5.is(ModTags.Blocks.DEAD_CORALS) || $$5.getBlock() == BOPBlocks.BARNACLES) && $$0.getBlockState($$4).isAir()) {
         $$0.setBlock($$2, $$3, 3);
         if ($$1.nextFloat() < 0.25F) {
            BuiltInRegistries.BLOCK
               .get(ModTags.Blocks.DEAD_CORALS)
               .flatMap($$1xx -> $$1xx.getRandomElement($$1))
               .<Block>map(Holder::value)
               .ifPresent($$2x -> $$0.setBlock($$4, (BlockState)$$2x.defaultBlockState().setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false), 2));
         } else if ($$1.nextFloat() < 0.05F) {
            $$0.setBlock(
               $$4,
               (BlockState)((BlockState)Blocks.GLOW_LICHEN.defaultBlockState().setValue(PipeBlock.DOWN, true)).setValue(SeaPickleBlock.WATERLOGGED, false),
               2
            );
         }

         for (Direction $$6 : Plane.HORIZONTAL) {
            if ($$1.nextFloat() < 0.2F) {
               BlockPos $$7 = $$2.relative($$6);
               if ($$0.getBlockState($$7).isAir() || $$0.getBlockState($$7).getBlock() == BOPBlocks.BARNACLES) {
                  BuiltInRegistries.BLOCK
                     .get(ModTags.Blocks.DEAD_WALL_CORALS)
                     .flatMap($$1xx -> $$1xx.getRandomElement($$1))
                     .<Block>map(Holder::value)
                     .ifPresent($$3x -> {
                        BlockState $$4x = (BlockState)$$3x.defaultBlockState().setValue(BaseCoralPlantTypeBlock.WATERLOGGED, false);
                        if ($$4x.hasProperty(BaseCoralWallFanBlock.FACING)) {
                           $$4x = (BlockState)$$4x.setValue(BaseCoralWallFanBlock.FACING, $$6);
                        }

                        $$0.setBlock($$7, $$4x, 2);
                     });
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
