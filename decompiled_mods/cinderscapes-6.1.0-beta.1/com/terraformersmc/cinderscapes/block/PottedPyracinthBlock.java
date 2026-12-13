package com.terraformersmc.cinderscapes.block;

import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PottedPyracinthBlock extends FlowerPotBlock {
   public PottedPyracinthBlock(Properties settings) {
      super(CinderscapesBlocks.PYRACINTH, settings);
   }

   @Environment(EnvType.CLIENT)
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      double x = pos.getX() + 0.5;
      double z = pos.getZ() + 0.5;
      level.addParticle(
         ParticleTypes.SMOKE,
         x + random.nextFloat() - 0.5,
         pos.getY() + random.nextFloat(),
         z + random.nextFloat() - 0.5,
         random.nextFloat() * 0.1 - 0.05,
         random.nextFloat() * 0.1 - 0.05,
         random.nextFloat() * 0.1 - 0.05
      );
      if (random.nextFloat() > 0.6) {
         level.addParticle(ParticleTypes.FLAME, x - 0.1F + random.nextFloat() * 0.2F, pos.getY() + 0.5F, z - 0.1F + random.nextFloat() * 0.2F, 0.0, 0.05F, 0.0);
      }
   }
}
