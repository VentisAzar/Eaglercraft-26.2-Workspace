package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import com.mojang.serialization.MapCodec;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LumaloopPlantBlock extends GrowingPlantBodyBlock {
   public static final MapCodec<LumaloopPlantBlock> CODEC = simpleCodec(LumaloopPlantBlock::new);
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

   public LumaloopPlantBlock(Properties p_i241195_1_) {
      super(p_i241195_1_, Direction.UP, SHAPE, false);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(LIT, false));
   }

   public MapCodec<LumaloopPlantBlock> codec() {
      return CODEC;
   }

   protected GrowingPlantHeadBlock getHeadBlock() {
      return (GrowingPlantHeadBlock)BOPBlocks.LUMALOOP;
   }

   public boolean canSurvive(BlockState p_196260_1_, LevelReader p_196260_2_, BlockPos p_196260_3_) {
      BlockPos blockpos = p_196260_3_.relative(this.growthDirection.getOpposite());
      BlockState blockstate = p_196260_2_.getBlockState(blockpos);
      Block block = blockstate.getBlock();
      return !this.canAttachTo(blockstate)
         ? false
         : block == this.getHeadBlock()
            || block == this.getBodyBlock()
            || block == Blocks.END_STONE
            || block == BOPBlocks.UNMAPPED_END_STONE
            || block == BOPBlocks.NULL_END_STONE
            || block == BOPBlocks.ALGAL_END_STONE;
   }

   public static ToIntFunction<BlockState> lightLevel(int level) {
      return state -> state.getValue(LIT) ? level : 0;
   }

   protected BlockState updateHeadAfterConvertedFromBody(BlockState $$0, BlockState $$1) {
      return (BlockState)$$1.setValue(LIT, (Boolean)$$0.getValue(LIT));
   }

   public void performBonemeal(ServerLevel $$0, RandomSource $$1, BlockPos $$2, BlockState $$3) {
      $$0.setBlock($$2, (BlockState)$$3.setValue(LIT, true), 2);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> p_56651_) {
      p_56651_.add(new Property[]{LIT});
   }
}
