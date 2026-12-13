package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading_detections.readonly_protection;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.TickContainerAccess;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(WorldGenRegion.class)
public abstract class MixinChunkRegion {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   @Final
   private ChunkStep generatingStep;
   @Shadow
   @Final
   private ChunkAccess center;

   @Shadow
   public abstract boolean ensureCanWrite(BlockPos var1);

   @WrapMethod(method = "lambda$new$0")
   private TickContainerAccess<BlockPos> wrapBlockScheduledTick(BlockPos pos, Operation<TickContainerAccess<BlockPos>> original) {
      if (this.ensureCanWrite(pos)) {
         return (TickContainerAccess<BlockPos>)original.call(new Object[]{pos});
      }

      LOGGER.warn(
         "Detected block scheduled tick access in a far chunk {}, pos: {}, status: {}, currently generating: {}",
         new Object[]{ChunkPos.containing(pos), pos, this.generatingStep.targetStatus(), this.center.getPos()}
      );
      return BlackholeTickAccess.emptyContainer();
   }

   @WrapMethod(method = "lambda$new$1")
   private TickContainerAccess<Fluid> wrapFluidScheduledTick(BlockPos pos, Operation<TickContainerAccess<Fluid>> original) {
      if (this.ensureCanWrite(pos)) {
         return (TickContainerAccess<Fluid>)original.call(new Object[]{pos});
      }

      LOGGER.warn(
         "Detected fluid scheduled tick access in a far chunk {}, pos: {}, status: {}, currently generating: {}",
         new Object[]{ChunkPos.containing(pos), pos, this.generatingStep.targetStatus(), this.center.getPos()}
      );
      return BlackholeTickAccess.emptyContainer();
   }
}
