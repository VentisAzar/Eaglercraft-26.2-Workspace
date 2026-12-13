package dev.isxander.controlify.platform.client.resource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public interface SimpleControlifyReloadListener<T> extends ControlifyReloadListener {
   @NotNull
   default CompletableFuture<Void> reload(
      SharedState sharedState, @NonNull Executor loadExecutor, @NonNull PreparationBarrier preparationBarrier, @NonNull Executor applyExecutor
   ) {
      return this.reload0(preparationBarrier, sharedState.resourceManager(), loadExecutor, applyExecutor);
   }

   @NotNull
   default CompletableFuture<Void> reload0(
      PreparationBarrier preparationBarrier, ResourceManager resourceManager, Executor loadExecutor, Executor applyExecutor
   ) {
      return this.load(resourceManager, loadExecutor)
         .<Object>thenCompose(preparationBarrier::wait)
         .thenCompose(data -> this.apply((T)data, resourceManager, applyExecutor));
   }

   CompletableFuture<T> load(ResourceManager manager, Executor executor);

   CompletableFuture<Void> apply(T data, ResourceManager manager, Executor executor);
}
