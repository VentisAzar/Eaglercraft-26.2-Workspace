package net.fabricmc.fabric.mixin.client.renderer.block.model;

import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(WeightedVariants.class)
abstract class WeightedVariantsMixin implements BlockStateModel {
   @Shadow
   @Final
   private WeightedList<BlockStateModel> list;

   public void emitQuads(
      QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest
   ) {
      ((BlockStateModel)this.list.getRandomOrThrow(random)).emitQuads(emitter, level, pos, state, random, cullTest);
   }

   public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return ((BlockStateModel)this.list.getRandomOrThrow(random)).createGeometryKey(level, pos, state, random);
   }

   public Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return ((BlockStateModel)((Weighted)this.list.unwrap().getFirst()).value()).particleMaterial(level, pos, state);
   }

   public @MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return ((BlockStateModel)this.list.getRandomOrThrow(random)).materialFlags(level, pos, state, random);
   }
}
