package com.ishland.c2me.base.mixin.access;

import java.util.BitSet;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.storage.IOWorker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(IOWorker.class)
public interface IStorageIoWorker {
   @Invoker("getOrCreateOldDataForRegion")
   CompletableFuture<BitSet> invokeGetOrComputeBlendingStatus(int var1, int var2);
}
