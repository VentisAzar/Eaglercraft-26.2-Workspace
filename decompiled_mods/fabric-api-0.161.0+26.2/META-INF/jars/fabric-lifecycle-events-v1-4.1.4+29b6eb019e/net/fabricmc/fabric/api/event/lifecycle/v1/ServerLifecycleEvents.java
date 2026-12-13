package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.CloseableResourceManager;

public final class ServerLifecycleEvents {
   public static final Event<ServerLifecycleEvents.ServerStarting> SERVER_STARTING = EventFactory.createArrayBacked(
      ServerLifecycleEvents.ServerStarting.class, callbacks -> server -> {
         for (ServerLifecycleEvents.ServerStarting callback : callbacks) {
            callback.onServerStarting(server);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.ServerStarted> SERVER_STARTED = EventFactory.createArrayBacked(
      ServerLifecycleEvents.ServerStarted.class, callbacks -> server -> {
         for (ServerLifecycleEvents.ServerStarted callback : callbacks) {
            callback.onServerStarted(server);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.ServerStopping> SERVER_STOPPING = EventFactory.createArrayBacked(
      ServerLifecycleEvents.ServerStopping.class, callbacks -> server -> {
         for (ServerLifecycleEvents.ServerStopping callback : callbacks) {
            callback.onServerStopping(server);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.ServerStopped> SERVER_STOPPED = EventFactory.createArrayBacked(
      ServerLifecycleEvents.ServerStopped.class, callbacks -> server -> {
         for (ServerLifecycleEvents.ServerStopped callback : callbacks) {
            callback.onServerStopped(server);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.SyncDataPackContents> SYNC_DATA_PACK_CONTENTS = EventFactory.createArrayBacked(
      ServerLifecycleEvents.SyncDataPackContents.class, callbacks -> (player, joined) -> {
         for (ServerLifecycleEvents.SyncDataPackContents callback : callbacks) {
            callback.onSyncDataPackContents(player, joined);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.StartDataPackReload> START_DATA_PACK_RELOAD = EventFactory.createArrayBacked(
      ServerLifecycleEvents.StartDataPackReload.class, callbacks -> (server, resourceManager) -> {
         for (ServerLifecycleEvents.StartDataPackReload callback : callbacks) {
            callback.startDataPackReload(server, resourceManager);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.EndDataPackReload> END_DATA_PACK_RELOAD = EventFactory.createArrayBacked(
      ServerLifecycleEvents.EndDataPackReload.class, callbacks -> (server, resourceManager, success) -> {
         for (ServerLifecycleEvents.EndDataPackReload callback : callbacks) {
            callback.endDataPackReload(server, resourceManager, success);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.BeforeSave> BEFORE_SAVE = EventFactory.createArrayBacked(
      ServerLifecycleEvents.BeforeSave.class, callbacks -> (server, flush, force) -> {
         for (ServerLifecycleEvents.BeforeSave callback : callbacks) {
            callback.onBeforeSave(server, flush, force);
         }
      }
   );
   public static final Event<ServerLifecycleEvents.AfterSave> AFTER_SAVE = EventFactory.createArrayBacked(
      ServerLifecycleEvents.AfterSave.class, callbacks -> (server, flush, force) -> {
         for (ServerLifecycleEvents.AfterSave callback : callbacks) {
            callback.onAfterSave(server, flush, force);
         }
      }
   );

   private ServerLifecycleEvents() {
   }

   @FunctionalInterface
   public interface AfterSave {
      void onAfterSave(MinecraftServer var1, boolean var2, boolean var3);
   }

   @FunctionalInterface
   public interface BeforeSave {
      void onBeforeSave(MinecraftServer var1, boolean var2, boolean var3);
   }

   @FunctionalInterface
   public interface EndDataPackReload {
      void endDataPackReload(MinecraftServer var1, CloseableResourceManager var2, boolean var3);
   }

   @FunctionalInterface
   public interface ServerStarted {
      void onServerStarted(MinecraftServer var1);
   }

   @FunctionalInterface
   public interface ServerStarting {
      void onServerStarting(MinecraftServer var1);
   }

   @FunctionalInterface
   public interface ServerStopped {
      void onServerStopped(MinecraftServer var1);
   }

   @FunctionalInterface
   public interface ServerStopping {
      void onServerStopping(MinecraftServer var1);
   }

   @FunctionalInterface
   public interface StartDataPackReload {
      void startDataPackReload(MinecraftServer var1, CloseableResourceManager var2);
   }

   @FunctionalInterface
   public interface SyncDataPackContents {
      void onSyncDataPackContents(ServerPlayer var1, boolean var2);
   }
}
