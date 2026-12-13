package net.fabricmc.fabric.api.client.model.loading.v1.wrapper;

import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public abstract class WrapperBlockStateModel implements BlockStateModel {
   protected BlockStateModel wrapped;

   protected WrapperBlockStateModel() {
   }

   protected WrapperBlockStateModel(BlockStateModel wrapped) {
      this.wrapped = wrapped;
   }

   public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
      this.wrapped.collectParts(random, parts);
   }

   public Baked particleMaterial() {
      return this.wrapped.particleMaterial();
   }

   public @MaterialFlags int materialFlags() {
      return this.wrapped.materialFlags();
   }

   public boolean hasMaterialFlag(@MaterialFlags int flag) {
      return this.wrapped.hasMaterialFlag(flag);
   }

   public void emitQuads(
      QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest
   ) {
      this.wrapped.emitQuads(emitter, level, pos, state, random, cullTest);
   }

   public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return this.wrapped.createGeometryKey(level, pos, state, random);
   }

   public Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return this.wrapped.particleMaterial(level, pos, state);
   }

   public @MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return this.wrapped.materialFlags(level, pos, state, random);
   }

   public boolean hasMaterialFlag(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, @MaterialFlags int flag) {
      return this.wrapped.hasMaterialFlag(level, pos, state, random, flag);
   }
}
