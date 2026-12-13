package net.fabricmc.fabric.impl.networking.client;

import io.netty.channel.ChannelFutureListener;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;
import net.fabricmc.fabric.impl.networking.AbstractNetworkAddon;
import net.fabricmc.fabric.impl.networking.payload.FriendlyByteBufLoginQueryRequestPayload;
import net.fabricmc.fabric.impl.networking.payload.FriendlyByteBufLoginQueryResponse;
import net.fabricmc.fabric.mixin.networking.client.accessor.ClientHandshakePacketListenerImplAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.resources.Identifier;

public final class ClientLoginNetworkAddon extends AbstractNetworkAddon<ClientLoginNetworking.LoginQueryRequestHandler> {
   private final ClientHandshakePacketListenerImpl listener;
   private final Minecraft client;
   private boolean firstResponse = true;

   public ClientLoginNetworkAddon(ClientHandshakePacketListenerImpl listener, Minecraft client) {
      super(ClientNetworkingImpl.LOGIN, "ClientLoginNetworkAddon for Client");
      this.listener = listener;
      this.client = client;
   }

   @Override
   protected void invokeInitEvent() {
      ((ClientLoginConnectionEvents.Init)ClientLoginConnectionEvents.INIT.invoker()).onLoginStart(this.listener, this.client);
   }

   public boolean handlePacket(ClientboundCustomQueryPacket packet) {
      FriendlyByteBufLoginQueryRequestPayload payload = (FriendlyByteBufLoginQueryRequestPayload)packet.payload();
      return this.handlePacket(packet.transactionId(), packet.payload().id(), payload.data());
   }

   private boolean handlePacket(int queryId, Identifier channelName, FriendlyByteBuf originalBuf) {
      this.logger.debug("Handling inbound login response with id {} and channel with name {}", queryId, channelName);
      if (this.firstResponse) {
         ((ClientLoginConnectionEvents.QueryStart)ClientLoginConnectionEvents.QUERY_START.invoker()).onLoginQueryStart(this.listener, this.client);
         this.firstResponse = false;
      }

      ClientLoginNetworking.LoginQueryRequestHandler handler = this.getHandler(channelName);
      if (handler == null) {
         return false;
      }

      FriendlyByteBuf buf = FriendlyByteBufs.slice(originalBuf);
      List<ChannelFutureListener> callbacks = new ArrayList<>();

      try {
         CompletableFuture<FriendlyByteBuf> future = handler.receive(this.client, this.listener, buf, callbacks::add);
         future.thenAccept(
            result -> {
               ServerboundCustomQueryAnswerPacket packet = new ServerboundCustomQueryAnswerPacket(
                  queryId, result == null ? null : new FriendlyByteBufLoginQueryResponse(result)
               );
               ((ClientHandshakePacketListenerImplAccessor)this.listener).getConnection().send(packet, operation -> {
                  for (ChannelFutureListener callback : callbacks) {
                     callback.operationComplete(operation);
                  }
               });
            }
         );
         return true;
      } catch (Throwable ex) {
         this.logger.error("Encountered exception while handling in channel with name \"{}\"", channelName, ex);
         throw ex;
      }
   }

   @Override
   protected void handleRegistration(Identifier channelName) {
   }

   @Override
   protected void handleUnregistration(Identifier channelName) {
   }

   @Override
   protected void invokeDisconnectEvent() {
      ((ClientLoginConnectionEvents.Disconnect)ClientLoginConnectionEvents.DISCONNECT.invoker()).onLoginDisconnect(this.listener, this.client);
   }

   @Override
   protected boolean isReservedChannel(Identifier channelName) {
      return false;
   }
}
