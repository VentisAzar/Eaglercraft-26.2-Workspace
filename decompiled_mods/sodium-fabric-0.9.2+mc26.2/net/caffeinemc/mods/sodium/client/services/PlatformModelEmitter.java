package net.caffeinemc.mods.sodium.client.services;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public interface PlatformModelEmitter {
   PlatformModelEmitter INSTANCE = Services.loadConditionalOr(PlatformModelEmitterProvider.class, DefaultModelEmitter::new);

   static PlatformModelEmitter getInstance() {
      return INSTANCE;
   }

   void emitModel(
      BlockStateModel var1,
      Predicate<Direction> var2,
      MutableQuadViewImpl var3,
      RandomSource var4,
      BlockAndTintGetter var5,
      BlockPos var6,
      BlockState var7,
      PlatformModelEmitter.Bufferer var8
   );

   @FunctionalInterface
   interface Bufferer {
      void emit(BlockStateModelPart var1, Predicate<Direction> var2, Consumer<MutableQuadViewImpl> var3);
   }
}
