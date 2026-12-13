package biomesoplenty.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HangingStrandBlock extends GrowingPlantBodyBlock {
   public static final MapCodec<HangingStrandBlock> CODEC = simpleCodec(HangingStrandBlock::new);
   public static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

   public HangingStrandBlock(Properties properties) {
      super(properties, Direction.DOWN, SHAPE, false);
   }

   public MapCodec<HangingStrandBlock> codec() {
      return CODEC;
   }

   protected GrowingPlantHeadBlock getHeadBlock() {
      return null;
   }

   public boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
      BlockPos blockpos = blockPos.relative(this.growthDirection.getOpposite());
      BlockState blockstate = levelReader.getBlockState(blockpos);
      Block block = blockstate.getBlock();
      return !this.canAttachTo(blockstate)
         ? false
         : block == this.getHeadBlock()
            || block == this.getBodyBlock()
            || blockstate.is(BlockTags.DRIPSTONE_REPLACEABLE) && blockstate.isFaceSturdy(levelReader, blockpos, Direction.DOWN);
   }

   public boolean isRandomlyTicking(BlockState state) {
      return false;
   }

   public void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource random) {
   }

   public boolean isValidBonemealTarget(LevelReader blockGetter, BlockPos blockPos, BlockState blockState) {
      return false;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos blockPos, BlockState blockState) {
      return false;
   }

   public void performBonemeal(ServerLevel serverLevel, RandomSource random, BlockPos blockPos, BlockState blockState) {
   }
}
