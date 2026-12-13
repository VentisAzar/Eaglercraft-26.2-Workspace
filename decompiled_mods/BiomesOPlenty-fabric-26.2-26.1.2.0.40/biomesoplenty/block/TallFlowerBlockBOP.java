package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class TallFlowerBlockBOP extends TallFlowerBlock {
   public TallFlowerBlockBOP(Properties properties) {
      super(properties);
   }

   public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand) {
      super.animateTick(stateIn, worldIn, pos, rand);
      Block block = stateIn.getBlock();
      if (block == BOPBlocks.ICY_IRIS && stateIn.getValue(HALF) == DoubleBlockHalf.UPPER && rand.nextInt(24) == 0) {
         worldIn.addParticle(
            ParticleTypes.SNOWFLAKE,
            pos.getX() + 0.5 + (rand.nextDouble() - rand.nextDouble()) * 2.0,
            pos.getY() + 1.0 + (rand.nextDouble() - rand.nextDouble()) * 2.0,
            pos.getZ() + 0.5 + (rand.nextDouble() - rand.nextDouble()) * 2.0,
            0.0,
            0.0,
            0.0
         );
      }
   }
}
