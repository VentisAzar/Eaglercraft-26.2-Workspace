package net.fabricmc.fabric.api.resource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;

@Deprecated
public interface SimpleResourceReloadListener<T> extends IdentifiableResourceReloadListener {
   default CompletableFuture<Void> reload(SharedState store, Executor loadExecutor, PreparationBarrier helper, Executor applyExecutor) {
      return this.load(store.resourceManager(), loadExecutor)
         .<Object>thenCompose(helper::wait)
         .thenCompose(o -> this.apply((T)o, store.resourceManager(), applyExecutor));
   }

   CompletableFuture<T> load(ResourceManager var1, Executor var2);

   CompletableFuture<Void> apply(T var1, ResourceManager var2, Executor var3);
}
