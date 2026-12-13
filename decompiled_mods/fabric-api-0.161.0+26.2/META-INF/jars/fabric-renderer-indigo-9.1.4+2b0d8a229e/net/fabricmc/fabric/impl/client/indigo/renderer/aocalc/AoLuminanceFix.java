package net.fabricmc.fabric.impl.client.indigo.renderer.aocalc;

import net.fabricmc.fabric.impl.client.indigo.Indigo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface AoLuminanceFix {
   AoLuminanceFix INSTANCE = Indigo.FIX_LUMINOUS_AO_SHADE ? AoLuminanceFix::fixed : AoLuminanceFix::vanilla;

   float apply(BlockGetter var1, BlockPos var2, BlockState var3);

   static float vanilla(BlockGetter level, BlockPos pos, BlockState state) {
      return state.getShadeBrightness(level, pos);
   }

   static float fixed(BlockGetter level, BlockPos pos, BlockState state) {
      return state.getLightEmission() == 0 ? state.getShadeBrightness(level, pos) : 1.0F;
   }
}
