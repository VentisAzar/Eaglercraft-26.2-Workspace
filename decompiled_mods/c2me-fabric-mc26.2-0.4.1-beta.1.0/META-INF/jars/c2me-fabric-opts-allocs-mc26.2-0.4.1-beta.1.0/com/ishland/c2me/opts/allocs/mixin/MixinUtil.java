package com.ishland.c2me.opts.allocs.mixin;

import com.ibm.asyncutil.util.Combinators;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Util.class)
public abstract class MixinUtil {
   @Overwrite
   public static <V> CompletableFuture<List<V>> sequence(List<CompletableFuture<V>> futures) {
      return Combinators.collect(futures, Collectors.toList()).toCompletableFuture();
   }

   @Overwrite
   public static <V> CompletableFuture<List<V>> sequenceFailFast(List<CompletableFuture<V>> futures) {
      CompletableFuture<List<V>> future = Combinators.collect(futures, Collectors.toList()).toCompletableFuture();
      BiConsumer<V, Throwable> action = (v, throwable) -> {
         if (throwable != null) {
            future.completeExceptionally(throwable);
         }
      };

      for (CompletableFuture<V> completableFuture : futures) {
         completableFuture.whenComplete(action);
      }

      return future;
   }

   @Overwrite
   public static <V> CompletableFuture<List<V>> sequenceFailFastAndCancel(List<CompletableFuture<V>> futures) {
      CompletableFuture<List<V>> future = Combinators.collect(futures, Collectors.toList()).toCompletableFuture();
      BiConsumer<V, Throwable> action = (v, throwable) -> {
         if (throwable != null) {
            future.completeExceptionally(throwable);
            futures.forEach(f -> f.cancel(false));
         }
      };

      for (CompletableFuture<V> completableFuture : futures) {
         completableFuture.whenComplete(action);
      }

      return future;
   }
}
