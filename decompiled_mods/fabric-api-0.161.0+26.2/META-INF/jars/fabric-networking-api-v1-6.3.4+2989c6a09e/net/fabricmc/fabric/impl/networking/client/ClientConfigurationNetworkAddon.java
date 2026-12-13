package net.fabricmc.fabric.impl.networking.client;

import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ServerboundConfigurationChannelEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.impl.networking.ChannelInfoHolder;
import net.fabricmc.fabric.impl.networking.RegistrationPayload;
import net.fabricmc.fabric.mixin.networking.client.accessor.ClientCommonPacketListenerImplAccessor;
import net.fabricmc.fabric.mixin.networking.client.accessor.ClientConfigurationPacketListenerImplAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class ClientConfigurationNetworkAddon
   extends ClientCommonNetworkAddon<ClientConfigurationNetworking.ConfigurationPayloadHandler<?>, ClientConfigurationPacketListenerImpl> {
   private final ClientConfigurationNetworkAddon.ContextImpl context;
   private boolean sentInitialRegisterPacket;
   private boolean hasStarted;

   public ClientConfigurationNetworkAddon(ClientConfigurationPacketListenerImpl listener, Minecraft client) {
      super(
         ClientNetworkingImpl.CONFIGURATION,
         ((ClientCommonPacketListenerImplAccessor)listener).getConnection(),
         "ClientPlayNetworkAddon for " + ((ClientConfigurationPacketListenerImplAccessor)listener).getLocalGameProfile().name(),
         listener,
         client
      );
      this.context = new ClientConfigurationNetworkAddon.ContextImpl(client, listener, this);
      this.registerPendingChannels((ChannelInfoHolder)this.connection, ConnectionProtocol.CONFIGURATION);
   }

   @Override
   protected void invokeInitEvent() {
      ((ClientConfigurationConnectionEvents.Init)ClientConfigurationConnectionEvents.INIT.invoker()).onConfigurationInit(this.listener, this.client);
   }

   @Override
   public void onServerReady() {
      super.onServerReady();
      this.invokeStartEvent();
   }

   @Override
   protected void receiveRegistration(boolean register, RegistrationPayload payload) {
      super.receiveRegistration(register, payload);
      if (register && !this.sentInitialRegisterPacket) {
         this.sendInitialChannelRegistrationPacket();
         this.sentInitialRegisterPacket = true;
         this.onServerReady();
      }
   }

   @Override
   public boolean handle(CustomPacketPayload payload) {
      boolean result = super.handle(payload);
      if (payload instanceof BrandPayload) {
         this.invokeStartEvent();
      }

      return result;
   }

   @Override
   protected boolean isOnReceiveThread() {
      return true;
   }

   private void invokeStartEvent() {
      if (!this.hasStarted) {
         this.hasStarted = true;
         ((ClientConfigurationConnectionEvents.Start)ClientConfigurationConnectionEvents.START.invoker()).onConfigurationStart(this.listener, this.client);
      }
   }

   protected void receive(ClientConfigurationNetworking.ConfigurationPayloadHandler<?> handler, CustomPacketPayload payload) {
      ((ClientConfigurationNetworking.ConfigurationPayloadHandler<CustomPacketPayload>)handler).receive(payload, this.context);
   }

   @Override
   public Packet<?> createPacket(CustomPacketPayload packet) {
      return ClientPlayNetworking.createServerboundPacket(packet);
   }

   @Override
   protected void invokeRegisterEvent(List<Identifier> ids) {
      ((ServerboundConfigurationChannelEvents.Register)ServerboundConfigurationChannelEvents.REGISTER.invoker())
         .onChannelRegister(this.listener, this, this.client, ids);
   }

   @Override
   protected void invokeUnregisterEvent(List<Identifier> ids) {
      ((ServerboundConfigurationChannelEvents.Unregister)ServerboundConfigurationChannelEvents.UNREGISTER.invoker())
         .onChannelUnregister(this.listener, this, this.client, ids);
   }

   public void handleComplete() {
      ((ClientConfigurationConnectionEvents.Complete)ClientConfigurationConnectionEvents.COMPLETE.invoker())
         .onConfigurationComplete(this.listener, this.client);
      ((ClientConfigurationConnectionEvents.Ready)ClientConfigurationConnectionEvents.READY.invoker()).onConfigurationReady(this.listener, this.client);
      ClientNetworkingImpl.setClientConfigurationAddon(null);
   }

   @Override
   protected void invokeDisconnectEvent() {
      ((ClientConfigurationConnectionEvents.Disconnect)ClientConfigurationConnectionEvents.DISCONNECT.invoker())
         .onConfigurationDisconnect(this.listener, this.client);
   }

   public ChannelInfoHolder getChannelInfoHolder() {
      return (ChannelInfoHolder)((ClientCommonPacketListenerImplAccessor)this.listener).getConnection();
   }

   private record ContextImpl(Minecraft client, ClientConfigurationPacketListenerImpl packetListener, PacketSender responseSender)
      implements ClientConfigurationNetworking.Context {
      private ContextImpl {
         Objects.requireNonNull(client, "client");
         Objects.requireNonNull(packetListener, "packetListener");
         Objects.requireNonNull(responseSender, "responseSender");
      }
   }
}
