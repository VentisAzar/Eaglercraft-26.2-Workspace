package com.finndog.moogs_structures.fabric;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;

public class FabricReloadListener implements IdentifiableResourceReloadListener {
   private final Identifier id;
   private final PreparableReloadListener listener;

   public FabricReloadListener(Identifier id, PreparableReloadListener listener) {
      this.id = id;
      this.listener = listener;
   }

   public Identifier getFabricId() {
      return this.id;
   }

   public CompletableFuture<Void> reload(SharedState sharedState, Executor executor, PreparationBarrier preparationBarrier, Executor executor2) {
      return this.listener.reload(sharedState, executor, preparationBarrier, executor2);
   }
}
