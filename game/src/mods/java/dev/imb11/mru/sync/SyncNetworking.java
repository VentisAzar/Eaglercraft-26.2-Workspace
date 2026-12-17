package dev.imb11.mru.sync;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;

public final class SyncNetworking {
   private static boolean initialized;

   private SyncNetworking() {
   }

   static void register(SyncedConfig<?> config) {
      init();
      PayloadTypeRegistry.clientboundPlay().register(config.syncType(), config.syncCodec());
      PayloadTypeRegistry.serverboundPlay().register(config.updateType(), config.updateCodec());
      ServerPlayNetworking.registerGlobalReceiver(config.updateType(), (payload, context) -> config.receiveUpdate(context.player(), payload.json()));
   }

   private static void init() {
      if (!initialized) {
         initialized = true;
         ServerLifecycleEvents.SERVER_STARTED.register(SyncedConfig::setServer);
         ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> SyncedConfig.setServer(null));
         ServerPlayConnectionEvents.JOIN.register((Join)(handler, sender, server) -> SyncedConfig.onServerJoin(handler.getPlayer()));
      }
   }

   public static boolean canSend(ServerPlayer player, Type<?> type) {
      return ServerPlayNetworking.canSend(player, type);
   }

   public static void send(ServerPlayer player, CustomPacketPayload payload) {
      ServerPlayNetworking.send(player, payload);
   }
}
