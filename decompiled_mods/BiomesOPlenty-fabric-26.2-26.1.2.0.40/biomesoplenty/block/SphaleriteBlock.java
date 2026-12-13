package biomesoplenty.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.Fluids;

public class SphaleriteBlock extends Block {
   public SphaleriteBlock(Properties properties) {
      super(properties);
   }

   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, worldIn, pos, rand);
      if (rand.nextInt(4) == 0
         && worldIn.getBlockState(pos.above()).getFluidState().getType() == Fluids.WATER
         && worldIn.getBlockState(pos.above()).getFluidState().getAmount() == 8) {
         worldIn.addAlwaysVisibleParticle(
            ParticleTypes.SULFUR_BUBBLES,
            pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 2.0,
            pos.getY() + 1.0,
            pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) / 2.0,
            0.0,
            0.0,
            0.0
         );
      }
   }
}
