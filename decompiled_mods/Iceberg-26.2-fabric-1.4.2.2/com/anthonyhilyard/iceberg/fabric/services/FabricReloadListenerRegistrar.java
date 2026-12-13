package com.anthonyhilyard.iceberg.fabric.services;

import com.anthonyhilyard.iceberg.services.IReloadListenerRegistrar;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;

public class FabricReloadListenerRegistrar implements IReloadListenerRegistrar {
   @Override
   public void registerListener(final PreparableReloadListener listener, final Identifier listenerId) {
      ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
         public CompletableFuture<Void> reload(SharedState sharedState, Executor executor, PreparationBarrier preparationBarrier, Executor executor2) {
            return listener.reload(sharedState, executor, preparationBarrier, executor2);
         }

         public Identifier getFabricId() {
            return listenerId;
         }

         public String getName() {
            return listener.getName();
         }
      });
   }

   @Override
   public void registerListener(final Supplier<PreparableReloadListener> listener, final Identifier listenerId) {
      ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
         public CompletableFuture<Void> reload(SharedState sharedState, Executor executor, PreparationBarrier preparationBarrier, Executor executor2) {
            return listener.get().reload(sharedState, executor, preparationBarrier, executor2);
         }

         public Identifier getFabricId() {
            return listenerId;
         }

         public String getName() {
            return listener.get().getName();
         }
      });
   }
}
