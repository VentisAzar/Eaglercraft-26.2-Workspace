package com.ishland.c2me.rewrites.chunksystem.mixin.async_serialization;

import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.ProtoChunkExtension;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldGenRegion.class)
public abstract class MixinChunkRegion implements WorldGenLevel {
   @WrapOperation(
      method = "setBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;updatePOIOnBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V"
      )
   )
   private void waitForFutureBeforeNotifyChanges(ServerLevel instance, BlockPos pos, BlockState oldBlock, BlockState newBlock, Operation<Void> operation) {
      if (this.getChunk(pos) instanceof ProtoChunk protoChunk) {
         CompletableFuture<Void> future = ((ProtoChunkExtension)protoChunk).getInitialMainThreadComputeFuture();
         if (future != null && !future.isDone()) {
            future.thenRun(() -> operation.call(new Object[]{instance, pos, oldBlock, newBlock}));
            return;
         }
      }

      operation.call(new Object[]{instance, pos, oldBlock, newBlock});
   }
}
