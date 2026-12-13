package com.ishland.c2me.rewrites.chunksystem.mixin;

import java.util.concurrent.Executor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ChunkGenerator.class)
public class MixinChunkGenerator {
   @ModifyArg(
      method = "createBiomes",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;supplyAsync(Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private Executor redirectBiomeExecutor(Executor executor) {
      return Runnable::run;
   }
}
