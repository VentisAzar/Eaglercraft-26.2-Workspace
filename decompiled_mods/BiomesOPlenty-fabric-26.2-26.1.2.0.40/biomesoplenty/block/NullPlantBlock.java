package biomesoplenty.block;

import biomesoplenty.init.ModTags;
import biomesoplenty.worldgen.feature.BOPTreeFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NullPlantBlock extends Block implements BonemealableBlock {
   protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

   public NullPlantBlock(Properties properties) {
      super(properties);
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      return SHAPE;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      BlockState groundState = worldIn.getBlockState(pos.below());
      return groundState.is(ModTags.Blocks.NULL_PLACEABLE) && groundState.isFaceSturdy(worldIn, pos.below(), Direction.UP);
   }

   protected BlockState updateShape(
      BlockState state,
      LevelReader level,
      ScheduledTickAccess tickAccess,
      BlockPos pos,
      Direction facing,
      BlockPos facingPos,
      BlockState facingState,
      RandomSource random
   ) {
      return !state.canSurvive(level, pos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, tickAccess, pos, facing, facingPos, facingState, random);
   }

   public boolean canBeReplaced(BlockState p_53910_, BlockPlaceContext p_53911_) {
      return true;
   }

   public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState) {
      return true;
   }

   public boolean isBonemealSuccess(Level level, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
      return randomSource.nextFloat() < 0.1;
   }

   public void performBonemeal(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
      this.growTree(serverLevel, randomSource, blockPos, blockState);
   }

   public boolean growTree(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState) {
      serverLevel.removeBlock(blockPos, false);
      Registry<ConfiguredFeature<?, ?>> configuredFeatureRegistry = serverLevel.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
      ConfiguredFeature<?, ?> feature = (ConfiguredFeature<?, ?>)((Reference)configuredFeatureRegistry.get(BOPTreeFeatures.NULL_TREE).orElseThrow()).value();
      if (feature.place(serverLevel, serverLevel.getChunkSource().getGenerator(), randomSource, blockPos)) {
         return true;
      }

      serverLevel.setBlock(blockPos, blockState, 3);
      return false;
   }
}
