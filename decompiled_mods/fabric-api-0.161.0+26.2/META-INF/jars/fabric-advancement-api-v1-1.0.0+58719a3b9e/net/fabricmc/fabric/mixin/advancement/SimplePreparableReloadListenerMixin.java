package net.fabricmc.fabric.mixin.advancement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import net.fabricmc.fabric.impl.advancement.AdvancementSourceTracker;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SimplePreparableReloadListener.class)
public class SimplePreparableReloadListenerMixin {
   @WrapOperation(
      method = "reload",
      at = @At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/CompletableFuture;thenCompose(Ljava/util/function/Function;)Ljava/util/concurrent/CompletableFuture;"
      )
   )
   private CompletableFuture<Object> discardAdvancementSourcesOnReloadFailure(
      CompletableFuture<Object> prepareFuture, Function<Object, CompletionStage<Object>> waitOnBarrier, Operation<CompletableFuture<Object>> original
   ) {
      Function<Object, CompletionStage<Object>> wrapped = prepared -> {
         CompletionStage<Object> waitFuture = waitOnBarrier.apply(prepared);
         if (prepared instanceof Map<?, ?> preparations) {
            waitFuture = waitFuture.whenComplete((result, throwable) -> {
               if (throwable != null) {
                  AdvancementSourceTracker.remove(preparations);
               }
            });
         }

         return waitFuture;
      };
      return (CompletableFuture<Object>)original.call(new Object[]{prepareFuture, wrapped});
   }
}
