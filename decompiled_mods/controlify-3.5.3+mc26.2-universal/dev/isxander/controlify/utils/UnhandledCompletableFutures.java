package dev.isxander.controlify.utils;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;

public final class UnhandledCompletableFutures {
   public static CompletableFuture<Void> run(Runnable runnable, Minecraft executor) {
      return supply(() -> {
         runnable.run();
         return null;
      }, executor);
   }

   public static <T> CompletableFuture<T> supply(Supplier<T> supplier, Minecraft executor) {
      CompletableFuture<T> future = new CompletableFuture<>();
      executor.schedule(() -> {
         try {
            future.complete(supplier.get());
         } catch (Exception e) {
            future.completeExceptionally(e);
            if (e instanceof ReportedException) {
               throw e;
            }
         }
      });
      return future;
   }
}
