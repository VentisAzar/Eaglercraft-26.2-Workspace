package net.fabricmc.fabric.impl.resource.loader;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;

public class ResourceManagerHelperImpl implements ResourceManagerHelper {
   private static final Map<PackType, ResourceManagerHelperImpl> registryMap = new HashMap<>();
   private final ResourceLoader resourceLoader;

   private ResourceManagerHelperImpl(PackType type) {
      this.resourceLoader = ResourceLoader.get(type);
   }

   public static ResourceManagerHelperImpl get(PackType type) {
      return registryMap.computeIfAbsent(type, ResourceManagerHelperImpl::new);
   }

   @Override
   public void registerReloadListener(IdentifiableResourceReloadListener listener) {
      this.resourceLoader.registerReloadListener(listener.getFabricId(), listener);
      listener.getFabricDependencies().forEach(dependency -> this.resourceLoader.addListenerOrdering(dependency, listener.getFabricId()));
   }

   @Override
   public void registerReloadListener(Identifier identifier, final Function<Provider, IdentifiableResourceReloadListener> listenerFactory) {
      this.resourceLoader.registerReloadListener(identifier, new PreparableReloadListener() {
         public CompletableFuture<Void> reload(SharedState store, Executor prepareExecutor, PreparationBarrier reloadSynchronizer, Executor applyExecutor) {
            Provider registries = (Provider)store.get(ResourceLoader.REGISTRY_LOOKUP_KEY);
            PreparableReloadListener resourceReloader = listenerFactory.apply(registries);
            return resourceReloader.reload(store, prepareExecutor, reloadSynchronizer, applyExecutor);
         }
      });
   }
}
