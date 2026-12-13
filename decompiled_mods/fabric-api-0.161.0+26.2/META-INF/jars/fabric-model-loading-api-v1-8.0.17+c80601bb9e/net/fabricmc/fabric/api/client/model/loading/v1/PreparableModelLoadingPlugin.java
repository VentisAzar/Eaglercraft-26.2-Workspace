package net.fabricmc.fabric.api.client.model.loading.v1;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.impl.client.model.loading.ModelLoadingPluginManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import org.jetbrains.annotations.UnmodifiableView;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@FunctionalInterface
public interface PreparableModelLoadingPlugin<T> {
   static <T> void register(PreparableModelLoadingPlugin.DataLoader<T> loader, PreparableModelLoadingPlugin<T> plugin) {
      ModelLoadingPluginManager.registerPlugin(loader, plugin);
   }

   static @UnmodifiableView List<PreparableModelLoadingPlugin.Holder<?>> getAll() {
      return ModelLoadingPluginManager.PREPARABLE_PLUGINS_VIEW;
   }

   void initialize(T var1, ModelLoadingPlugin.Context var2);

   @FunctionalInterface
   interface DataLoader<T> {
      CompletableFuture<T> load(SharedState var1, Executor var2);
   }

   @NonExtendable
   interface Holder<T> {
      PreparableModelLoadingPlugin.DataLoader<T> loader();

      PreparableModelLoadingPlugin<T> plugin();
   }
}
