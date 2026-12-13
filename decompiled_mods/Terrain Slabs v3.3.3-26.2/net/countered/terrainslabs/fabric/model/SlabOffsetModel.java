package net.countered.terrainslabs.fabric.model;

import java.util.List;
import java.util.function.Predicate;
import net.countered.terrainslabs.util.OnTopHelper;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jspecify.annotations.Nullable;

public class SlabOffsetModel implements BlockStateModel {
   private final BlockStateModel wrapped;

   public SlabOffsetModel(BlockStateModel wrapped) {
      this.wrapped = wrapped;
   }

   public void emitQuads(
      QuadEmitter emitter, BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest
   ) {
      boolean slabBelow = this.isPosSlab(blockView, pos.below());
      boolean isAboveShifted = this.isAboveShifted(blockView, state, pos);
      boolean shouldShift = isAboveShifted || slabBelow;
      if ((shouldShift || this.hasSlabNeighbor(blockView, pos)) && OnTopHelper.terrain_slabs$isStateValidOnTop(state)) {
         MutableMesh mesh = Renderer.get().mutableMesh();
         this.wrapped.emitQuads(mesh.emitter(), blockView, pos, state, random, dir -> false);
         mesh.forEach(quad -> {
            Direction face = quad.cullFace();
            boolean neighborOnSlab = face != null && this.isNeighborOnSlab(blockView, pos, face);
            if (shouldShift || neighborOnSlab || face == null || !cullTest.test(face)) {
               emitter.copyFrom(quad);
               if (shouldShift) {
                  for (int i = 0; i < 4; i++) {
                     emitter.pos(i, quad.x(i), quad.y(i) - 0.5F, quad.z(i));
                  }
               }

               if (shouldShift || neighborOnSlab) {
                  emitter.cullFace(null);
               }

               emitter.emit();
            }
         });
      } else {
         this.wrapped.emitQuads(emitter, blockView, pos, state, random, cullTest);
      }
   }

   private boolean isAboveShifted(BlockAndTintGetter blockView, BlockState state, BlockPos pos) {
      return state.getBlock() instanceof DoublePlantBlock && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER
         ? this.isPosSlab(blockView, pos.below(2))
         : false;
   }

   private boolean isPosSlab(BlockAndTintGetter blockView, BlockPos pos) {
      BlockState state = blockView.getBlockState(pos);
      return state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
   }

   private boolean isNeighborOnSlab(BlockAndTintGetter blockView, BlockPos pos, Direction dir) {
      BlockPos neighborPos = pos.relative(dir);
      BlockState below = blockView.getBlockState(neighborPos.below());
      return below.getBlock() instanceof SlabBlock && below.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
   }

   private boolean hasSlabNeighbor(BlockAndTintGetter blockView, BlockPos pos) {
      for (Direction dir : Direction.values()) {
         if (this.isNeighborOnSlab(blockView, pos, dir)) {
            return true;
         }
      }

      return false;
   }

   public @Nullable Object createGeometryKey(BlockAndTintGetter blockView, BlockPos pos, BlockState state, RandomSource random) {
      return super.createGeometryKey(blockView, pos, state, random);
   }

   public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
      this.wrapped.collectParts(random, output);
   }

   public Baked particleMaterial() {
      return this.wrapped.particleMaterial();
   }

   public @MaterialFlags int materialFlags() {
      return this.wrapped.materialFlags();
   }
}
