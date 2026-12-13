package net.fabricmc.fabric.api.permission.v1;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

public final class PermissionEvents {
   public static final Event<PermissionEvents.OnRequest> ON_REQUEST = EventFactory.createArrayBacked(
      PermissionEvents.OnRequest.class, arr -> new PermissionEvents.OnRequest() {
         @Override
         public <T> @Nullable T handlePermissionRequest(PermissionContext context, PermissionNode<T> permission) {
            for (PermissionEvents.OnRequest callback : arr) {
               T out = callback.handlePermissionRequest(context, permission);
               if (out != null) {
                  return out;
               }
            }

            return null;
         }
      }
   );
   public static final Event<PermissionEvents.PrepareOfflinePlayer> PREPARE_OFFLINE_PLAYER = EventFactory.createArrayBacked(
      PermissionEvents.PrepareOfflinePlayer.class,
      (PermissionEvents.PrepareOfflinePlayer)(var0, var1) -> CompletableFuture.completedFuture(null),
      arr -> (context, server) -> {
         ArrayList<CompletableFuture<Consumer<MutablePermissionContext>>> list = new ArrayList<>();

         for (PermissionEvents.PrepareOfflinePlayer callback : arr) {
            list.add(callback.prepareOfflinePlayer(context, server));
         }

         return CompletableFuture.allOf(list.toArray(CompletableFuture[]::new)).thenApply(var1x -> mutableContext -> {
            for (CompletableFuture<Consumer<MutablePermissionContext>> future : list) {
               Consumer<MutablePermissionContext> consumer = future.getNow(null);
               if (consumer != null) {
                  consumer.accept(mutableContext);
               }
            }
         });
      }
   );

   private PermissionEvents() {
   }

   @FunctionalInterface
   public interface OnRequest {
      <T> @Nullable T handlePermissionRequest(PermissionContext var1, PermissionNode<T> var2);
   }

   @FunctionalInterface
   public interface PrepareOfflinePlayer {
      CompletableFuture<@Nullable Consumer<MutablePermissionContext>> prepareOfflinePlayer(PermissionContext var1, MinecraftServer var2);
   }
}
