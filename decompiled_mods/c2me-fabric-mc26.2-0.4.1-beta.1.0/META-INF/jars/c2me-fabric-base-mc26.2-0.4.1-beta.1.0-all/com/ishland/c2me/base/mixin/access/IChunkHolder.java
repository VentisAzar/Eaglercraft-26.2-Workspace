package com.ishland.c2me.base.mixin.access;

import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ChunkHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChunkHolder.class)
public interface IChunkHolder {
   @Invoker("addSaveDependency")
   void invokeCombineSavingFuture(CompletableFuture<?> var1);
}
