package biomesoplenty.block;

import biomesoplenty.api.damagesource.BOPDamageTypes;
import biomesoplenty.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.pathfinder.PathComputationType;

public class PotentSphaleriteBlock extends SphaleriteBlock {
   public PotentSphaleriteBlock(Properties properties) {
      super(properties);
   }

   public void stepOn(Level level, BlockPos p_153778_, BlockState p_153779_, Entity p_153780_) {
      if (!p_153780_.fireImmune() && p_153780_ instanceof LivingEntity) {
         p_153780_.hurt(level.damageSources().source(BOPDamageTypes.FUMAROLE), 1.0F);
      }

      super.stepOn(level, p_153778_, p_153779_, p_153780_);
   }

   @Override
   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, worldIn, pos, rand);
      worldIn.addAlwaysVisibleParticle(
         ModParticles.STEAM,
         pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
         pos.getY() + 1.0,
         pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 6.0,
         0.0,
         0.02,
         0.0
      );
   }

   protected boolean isPathfindable(BlockState state, PathComputationType computationType) {
      return false;
   }
}
