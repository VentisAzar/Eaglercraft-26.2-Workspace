package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.api.damagesource.BOPDamageTypes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.pathfinder.PathComputationType;

public class BrambleBlock extends PipeBlock {
   public static final MapCodec<BrambleBlock> CODEC = simpleCodec(BrambleBlock::new);

   public BrambleBlock(Properties builder) {
      super(8.0F, builder);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(NORTH, false))
                        .setValue(EAST, false))
                     .setValue(SOUTH, false))
                  .setValue(WEST, false))
               .setValue(UP, false))
            .setValue(DOWN, false)
      );
   }

   public MapCodec<BrambleBlock> codec() {
      return CODEC;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.makeConnections(context.getLevel(), context.getClickedPos());
   }

   public BlockState makeConnections(BlockGetter reader, BlockPos pos) {
      BlockState block = reader.getBlockState(pos.below());
      BlockState block1 = reader.getBlockState(pos.above());
      BlockState block2 = reader.getBlockState(pos.north());
      BlockState block3 = reader.getBlockState(pos.east());
      BlockState block4 = reader.getBlockState(pos.south());
      BlockState block5 = reader.getBlockState(pos.west());
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState()
                        .setValue(
                           DOWN,
                           block.getBlock() == this
                              || block.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block.getValue(BrambleLeavesBlock.FACING) == Direction.DOWN
                              || Block.isShapeFullBlock(block.getCollisionShape(reader, pos.below()))
                        ))
                     .setValue(
                        UP,
                        block1.getBlock() == this
                           || block1.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block1.getValue(BrambleLeavesBlock.FACING) == Direction.UP
                           || Block.isShapeFullBlock(block1.getCollisionShape(reader, pos.above()))
                     ))
                  .setValue(
                     NORTH,
                     block2.getBlock() == this
                        || block2.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block2.getValue(BrambleLeavesBlock.FACING) == Direction.NORTH
                        || Block.isShapeFullBlock(block2.getCollisionShape(reader, pos.north()))
                  ))
               .setValue(
                  EAST,
                  block3.getBlock() == this
                     || block3.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block3.getValue(BrambleLeavesBlock.FACING) == Direction.EAST
                     || Block.isShapeFullBlock(block3.getCollisionShape(reader, pos.east()))
               ))
            .setValue(
               SOUTH,
               block4.getBlock() == this
                  || block4.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block4.getValue(BrambleLeavesBlock.FACING) == Direction.SOUTH
                  || Block.isShapeFullBlock(block4.getCollisionShape(reader, pos.south()))
            ))
         .setValue(
            WEST,
            block5.getBlock() == this
               || block5.getBlock() == BOPBlocks.BRAMBLE_LEAVES && block5.getValue(BrambleLeavesBlock.FACING) == Direction.WEST
               || Block.isShapeFullBlock(block5.getCollisionShape(reader, pos.west()))
         );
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
      Block block = facingState.getBlock();
      boolean flag = block == this
         || block == BOPBlocks.BRAMBLE_LEAVES && facingState.getValue(BrambleLeavesBlock.FACING) == facing
         || Block.isShapeFullBlock(facingState.getCollisionShape(level, facingPos));
      return (BlockState)state.setValue((Property)PROPERTY_BY_DIRECTION.get(facing), flag);
   }

   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean b) {
      if (entity instanceof Player playerEntity) {
         playerEntity.hurt(level.damageSources().source(BOPDamageTypes.BRAMBLE), 1.0F);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{NORTH, EAST, SOUTH, WEST, UP, DOWN});
   }

   protected boolean isPathfindable(BlockState state, PathComputationType computationType) {
      return false;
   }
}
