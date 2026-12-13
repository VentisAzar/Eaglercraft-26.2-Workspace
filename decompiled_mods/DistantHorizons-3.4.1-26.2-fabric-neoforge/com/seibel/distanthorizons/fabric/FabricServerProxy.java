package com.seibel.distanthorizons.fabric;

import com.seibel.distanthorizons.common.AbstractModInitializer;
import com.seibel.distanthorizons.common.AbstractPluginPacketSender;
import com.seibel.distanthorizons.common.CommonPacketPayload;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.misc.ServerPlayerWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ServerLevelWrapper;
import com.seibel.distanthorizons.core.api.internal.ServerApi;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IPluginPacketSender;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Unload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class FabricServerProxy implements AbstractModInitializer.IEventProxy {
   private static final ServerApi SERVER_API = ServerApi.INSTANCE;
   private static final AbstractPluginPacketSender PACKET_SENDER = (AbstractPluginPacketSender)SingletonInjector.INSTANCE.get(IPluginPacketSender.class);
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private final boolean isDedicatedServer;

   public FabricServerProxy(boolean isDedicatedServer) {
      this.isDedicatedServer = isDedicatedServer;
   }

   private IClientLevelWrapper getClientLevelWrapper(ClientLevel level) {
      return ClientLevelWrapper.getWrapper(level);
   }

   private ServerLevelWrapper getServerLevelWrapper(ServerLevel level) {
      return ServerLevelWrapper.getWrapper(level);
   }

   private ServerPlayerWrapper getServerPlayerWrapper(ServerPlayer player) {
      return ServerPlayerWrapper.getWrapper(player);
   }

   @Override
   public void registerEvents() {
      LOGGER.info("Registering Fabric Server Events");
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> ServerApi.INSTANCE.serverLoadEvent(this.isDedicatedServer));
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> ServerApi.INSTANCE.serverUnloadEvent());
      ServerLevelEvents.LOAD.register((Load)(server, level) -> ServerApi.INSTANCE.serverLevelLoadEvent(this.getServerLevelWrapper(level)));
      ServerLevelEvents.UNLOAD.register((Unload)(server, level) -> ServerApi.INSTANCE.serverLevelUnloadEvent(this.getServerLevelWrapper(level)));
      ServerChunkEvents.CHUNK_LOAD.register((net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Load)(server, chunk, generated) -> {
         ILevelWrapper level = this.getServerLevelWrapper((ServerLevel)chunk.getLevel());
         ServerApi.INSTANCE.serverChunkLoadEvent(new ChunkWrapper(chunk, level), level);
      });
      ServerPlayConnectionEvents.JOIN
         .register((Join)(handler, sender, server) -> ServerApi.INSTANCE.serverPlayerJoinEvent(this.getServerPlayerWrapper(handler.player)));
      ServerPlayConnectionEvents.DISCONNECT
         .register((Disconnect)(handler, server) -> ServerApi.INSTANCE.serverPlayerDisconnectEvent(this.getServerPlayerWrapper(handler.player)));
      PayloadTypeRegistry.serverboundPlay().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
      if (this.isDedicatedServer) {
         PayloadTypeRegistry.clientboundPlay().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
      }

      ServerPlayNetworking.registerGlobalReceiver(CommonPacketPayload.TYPE, (payload, context) -> {
         if (payload.message() != null) {
            ServerApi.INSTANCE.pluginMessageReceived(ServerPlayerWrapper.getWrapper(context.player()), payload.message());
         }
      });
   }
}
