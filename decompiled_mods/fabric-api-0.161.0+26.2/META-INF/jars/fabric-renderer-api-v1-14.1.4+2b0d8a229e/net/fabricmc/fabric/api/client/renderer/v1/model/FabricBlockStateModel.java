package net.fabricmc.fabric.api.client.renderer.v1.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface FabricBlockStateModel {
   default void emitQuads(
      QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest
   ) {
      boolean cutoutLeaves = (Boolean)Minecraft.getInstance().options.cutoutLeaves().get();
      boolean forceOpaque = ModelBlockRenderer.forceOpaque(cutoutLeaves, state);
      if (forceOpaque) {
         emitter.pushTransform(quad -> {
            quad.chunkLayer(ChunkSectionLayer.SOLID);
            return true;
         });
      }

      List<BlockStateModelPart> parts = new ArrayList<>();
      ((BlockStateModel)this).collectParts(random, parts);
      int partCount = parts.size();

      for (int i = 0; i < partCount; i++) {
         parts.get(i).emitQuads(emitter, cullTest);
      }

      if (forceOpaque) {
         emitter.popTransform();
      }
   }

   default @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return null;
   }

   default Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return ((BlockStateModel)this).particleMaterial();
   }

   default @MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return ((BlockStateModel)this).materialFlags();
   }

   default boolean hasMaterialFlag(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, @MaterialFlags int flag) {
      return (this.materialFlags(level, pos, state, random) & flag) != 0;
   }
}
