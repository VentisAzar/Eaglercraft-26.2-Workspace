package dev.architectury.registry;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.fabric.ReloadListenerRegistryImpl;
import java.util.Collection;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public final class ReloadListenerRegistry {
   private ReloadListenerRegistry() {
   }

   public static void register(PackType type, PreparableReloadListener listener, Identifier listenerId) {
      register(type, listener, listenerId, List.of());
   }

   @ExpectPlatform
   @Transformed
   public static void register(PackType type, PreparableReloadListener listener, Identifier listenerId, Collection<Identifier> dependencies) {
      ReloadListenerRegistryImpl.register(type, listener, listenerId, dependencies);
   }
}
