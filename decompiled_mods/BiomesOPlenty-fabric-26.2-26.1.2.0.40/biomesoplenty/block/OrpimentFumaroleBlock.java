package biomesoplenty.block;

import biomesoplenty.api.damagesource.BOPDamageTypes;
import biomesoplenty.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class OrpimentFumaroleBlock extends Block {
   protected static final VoxelShape SHAPE_TOP = Block.box(4.0, 10.0, 4.0, 12.0, 16.0, 12.0);
   protected static final VoxelShape SHAPE_BOTTOM = Block.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);
   protected static final VoxelShape FULL_SHAPE = Shapes.or(SHAPE_TOP, SHAPE_BOTTOM);

   public OrpimentFumaroleBlock(Properties properties) {
      super(properties);
   }

   public void stepOn(Level level, BlockPos p_153778_, BlockState p_153779_, Entity p_153780_) {
      if (!p_153780_.fireImmune() && p_153780_ instanceof LivingEntity) {
         p_153780_.hurt(level.damageSources().source(BOPDamageTypes.FUMAROLE), 1.0F);
      }

      super.stepOn(level, p_153778_, p_153779_, p_153780_);
   }

   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, worldIn, pos, rand);
      if (worldIn.getBlockState(pos.above()).isAir()) {
         worldIn.addAlwaysVisibleParticle(
            ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
            pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
            pos.getY() + 1.0,
            pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
            0.0,
            0.02,
            0.0
         );
         if (rand.nextInt(6) == 0) {
            for (int i = 0; i < 5; i++) {
               worldIn.addParticle(
                  ParticleTypes.LAVA,
                  pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
                  pos.getY() + 1.0,
                  pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
                  0.0,
                  0.0,
                  0.0
               );
            }
         }
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext selectionContext) {
      return FULL_SHAPE;
   }

   public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
      BlockState groundState = worldIn.getBlockState(pos.below());
      return groundState.is(ModTags.Blocks.ORPIMENT_DECORATION_PLACEABLE) && groundState.isFaceSturdy(worldIn, pos.below(), Direction.UP);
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

   protected boolean isPathfindable(BlockState state, PathComputationType computationType) {
      return false;
   }
}
