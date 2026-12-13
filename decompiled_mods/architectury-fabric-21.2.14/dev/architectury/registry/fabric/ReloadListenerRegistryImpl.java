package dev.architectury.registry.fabric;

import com.google.common.primitives.Longs;
import java.security.SecureRandom;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import org.apache.commons.lang3.StringUtils;

public class ReloadListenerRegistryImpl {
   private static final SecureRandom RANDOM = new SecureRandom();

   public static void register(PackType type, final PreparableReloadListener listener, Identifier listenerId, final Collection<Identifier> dependencies) {
      byte[] bytes = new byte[8];
      RANDOM.nextBytes(bytes);
      final Identifier id = listenerId != null
         ? listenerId
         : Identifier.parse("architectury:reload_" + StringUtils.leftPad(Math.abs(Longs.fromByteArray(bytes)) + "", 19, '0'));
      ResourceManagerHelper.get(type).registerReloadListener(new IdentifiableResourceReloadListener() {
         public Identifier getFabricId() {
            return id;
         }

         public String getName() {
            return listener.getName();
         }

         public Collection<Identifier> getFabricDependencies() {
            return dependencies;
         }

         public CompletableFuture<Void> reload(SharedState sharedState, Executor executor, PreparationBarrier preparationBarrier, Executor executor2) {
            return listener.reload(sharedState, executor, preparationBarrier, executor2);
         }
      });
   }
}
