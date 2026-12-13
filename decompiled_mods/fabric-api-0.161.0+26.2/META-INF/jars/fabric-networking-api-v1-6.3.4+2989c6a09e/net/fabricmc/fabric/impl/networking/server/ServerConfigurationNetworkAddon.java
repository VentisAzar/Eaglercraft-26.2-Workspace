package net.fabricmc.fabric.impl.networking.server;

import io.netty.channel.ChannelFutureListener;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.networking.v1.ClientboundConfigurationChannelEvents;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.impl.networking.AbstractChanneledNetworkAddon;
import net.fabricmc.fabric.impl.networking.ChannelInfoHolder;
import net.fabricmc.fabric.impl.networking.NetworkingImpl;
import net.fabricmc.fabric.impl.networking.RegistrationPayload;
import net.fabricmc.fabric.mixin.networking.accessor.ServerCommonPacketListenerImplAccessor;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.jspecify.annotations.Nullable;

public final class ServerConfigurationNetworkAddon extends AbstractChanneledNetworkAddon<ServerConfigurationNetworking.ConfigurationPacketHandler<?>> {
   private final ServerConfigurationPacketListenerImpl listener;
   private final MinecraftServer server;
   private final ServerConfigurationNetworking.Context context;
   private ServerConfigurationNetworkAddon.RegisterState registerState = ServerConfigurationNetworkAddon.RegisterState.NOT_SENT;
   private @Nullable String clientBrand = null;
   private boolean isReconfiguring = false;

   public ServerConfigurationNetworkAddon(ServerConfigurationPacketListenerImpl listener, MinecraftServer server) {
      super(
         ServerNetworkingImpl.CONFIGURATION,
         ((ServerCommonPacketListenerImplAccessor)listener).getConnection(),
         "ServerConfigurationNetworkAddon for " + listener.getOwner().name()
      );
      this.listener = listener;
      this.server = server;
      this.context = new ServerConfigurationNetworkAddon.ContextImpl(server, listener, this);
      this.registerPendingChannels((ChannelInfoHolder)this.connection, ConnectionProtocol.CONFIGURATION);
   }

   @Override
   public boolean handle(CustomPacketPayload payload) {
      if (payload instanceof BrandPayload brandPayload) {
         this.clientBrand = brandPayload.brand();
         return false;
      } else {
         return super.handle(payload);
      }
   }

   @Override
   protected boolean isOnReceiveThread() {
      return true;
   }

   @Override
   protected void invokeInitEvent() {
   }

   public void preConfiguration() {
      ((ServerConfigurationConnectionEvents.Configure)ServerConfigurationConnectionEvents.BEFORE_CONFIGURE.invoker())
         .onSendConfiguration(this.listener, this.server);
   }

   public void configuration() {
      ((ServerConfigurationConnectionEvents.Configure)ServerConfigurationConnectionEvents.CONFIGURE.invoker()).onSendConfiguration(this.listener, this.server);
   }

   public boolean startConfiguration() {
      if (this.registerState == ServerConfigurationNetworkAddon.RegisterState.NOT_SENT) {
         this.sendInitialChannelRegistrationPacket();
         this.sendPacket(new ClientboundPingPacket(16430876));
         this.registerState = ServerConfigurationNetworkAddon.RegisterState.SENT;
         return true;
      } else if (this.registerState != ServerConfigurationNetworkAddon.RegisterState.RECEIVED
         && this.registerState != ServerConfigurationNetworkAddon.RegisterState.NOT_RECEIVED) {
         throw new IllegalStateException();
      } else {
         return false;
      }
   }

   @Override
   protected void receiveRegistration(boolean register, RegistrationPayload resolvable) {
      super.receiveRegistration(register, resolvable);
      if (register && this.registerState == ServerConfigurationNetworkAddon.RegisterState.SENT) {
         this.registerState = ServerConfigurationNetworkAddon.RegisterState.RECEIVED;
         this.listener.startConfiguration();
      }
   }

   public void onPong(int parameter) {
      if (this.registerState == ServerConfigurationNetworkAddon.RegisterState.SENT) {
         this.registerState = ServerConfigurationNetworkAddon.RegisterState.NOT_RECEIVED;
         this.listener.startConfiguration();
      }
   }

   protected void receive(ServerConfigurationNetworking.ConfigurationPacketHandler<?> listener, CustomPacketPayload payload) {
      ((ServerConfigurationNetworking.ConfigurationPacketHandler<CustomPacketPayload>)listener).receive(payload, this.context);
   }

   @Override
   protected void schedule(Runnable task) {
      this.server.execute(task);
   }

   @Override
   public Packet<?> createPacket(CustomPacketPayload packet) {
      return ServerConfigurationNetworking.createClientboundPacket(packet);
   }

   @Override
   protected void invokeRegisterEvent(List<Identifier> ids) {
      ((ClientboundConfigurationChannelEvents.Register)ClientboundConfigurationChannelEvents.REGISTER.invoker())
         .onChannelRegister(this.listener, this, this.server, ids);
   }

   @Override
   protected void invokeUnregisterEvent(List<Identifier> ids) {
      ((ClientboundConfigurationChannelEvents.Unregister)ClientboundConfigurationChannelEvents.UNREGISTER.invoker())
         .onChannelUnregister(this.listener, this, this.server, ids);
   }

   @Override
   protected void handleRegistration(Identifier channelName) {
      if (this.registerState != ServerConfigurationNetworkAddon.RegisterState.NOT_SENT) {
         RegistrationPayload registrationPayload = this.createRegistrationPayload(RegistrationPayload.REGISTER, Collections.singleton(channelName));
         if (registrationPayload != null) {
            this.sendPacket(registrationPayload);
         }
      }
   }

   @Override
   protected void handleUnregistration(Identifier channelName) {
      if (this.registerState != ServerConfigurationNetworkAddon.RegisterState.NOT_SENT) {
         RegistrationPayload registrationPayload = this.createRegistrationPayload(RegistrationPayload.UNREGISTER, Collections.singleton(channelName));
         if (registrationPayload != null) {
            this.sendPacket(registrationPayload);
         }
      }
   }

   @Override
   protected void invokeDisconnectEvent() {
      ((ServerConfigurationConnectionEvents.Disconnect)ServerConfigurationConnectionEvents.DISCONNECT.invoker())
         .onConfigureDisconnect(this.listener, this.server);
   }

   @Override
   protected boolean isReservedChannel(Identifier channelName) {
      return NetworkingImpl.isReservedCommonChannel(channelName);
   }

   @Override
   public void sendPacket(Packet<?> packet, ChannelFutureListener callback) {
      this.listener.send(packet, callback);
   }

   public @Nullable String getClientBrand() {
      return this.clientBrand;
   }

   public boolean isReconfiguring() {
      return this.isReconfiguring;
   }

   public void setReconfiguring() {
      this.isReconfiguring = true;
   }

   public ChannelInfoHolder getChannelInfoHolder() {
      return (ChannelInfoHolder)((ServerCommonPacketListenerImplAccessor)this.listener).getConnection();
   }

   private record ContextImpl(MinecraftServer server, ServerConfigurationPacketListenerImpl packetListener, PacketSender responseSender)
      implements ServerConfigurationNetworking.Context {
      private ContextImpl {
         Objects.requireNonNull(server, "server");
         Objects.requireNonNull(packetListener, "packetListener");
         Objects.requireNonNull(responseSender, "responseSender");
      }
   }

   private enum RegisterState {
      NOT_SENT,
      SENT,
      RECEIVED,
      NOT_RECEIVED;
   }
}
