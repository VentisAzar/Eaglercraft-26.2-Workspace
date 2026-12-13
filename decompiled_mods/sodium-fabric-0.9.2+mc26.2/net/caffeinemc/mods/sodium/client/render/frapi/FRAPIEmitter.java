package net.caffeinemc.mods.sodium.client.render.frapi;

import java.util.function.Predicate;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.ExtendedMutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.services.PlatformModelEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class FRAPIEmitter implements PlatformModelEmitter {
   @Override
   public void emitModel(
      BlockStateModel model,
      Predicate<Direction> cullTest,
      MutableQuadViewImpl quad,
      RandomSource random,
      BlockAndTintGetter blockView,
      BlockPos pos,
      BlockState state,
      PlatformModelEmitter.Bufferer defaultBuffer
   ) {
      model.emitQuads(((ExtendedMutableQuadViewImpl)quad).getWrapper(), blockView, pos, state, random, cullTest);
   }
}
