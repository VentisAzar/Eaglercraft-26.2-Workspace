package dev.isxander.controlify.neoforge.platform.network;

import dev.isxander.controlify.platform.network.C2SNetworkApi;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class C2SNetworkApiNeoforge implements C2SNetworkApi {
   private final Map<Identifier, C2SNetworkApi.PacketListener<?>> packetListeners = new HashMap<>();

   @Override
   public <T> void sendPacket(Identifier channel, T packet) {
      ClientPacketDistributor.sendToServer(this.createPayload(channel, packet), new CustomPacketPayload[0]);
   }

   @Override
   public <T> CustomPacketPayload createPayload(Identifier channel, T packet) {
      return new NeoforgePacketWrapper(channel, packet);
   }

   @Override
   public <T> void listenForPacket(Identifier channel, C2SNetworkApi.PacketListener<T> listener) {
      C2SNetworkApi.PacketListener<T> existingListener = this.getPacketListener(channel);
      C2SNetworkApi.PacketListener<T> chainedListener = (payload, sender) -> {
         existingListener.listen(payload, sender);
         listener.listen(payload, sender);
      };
      this.packetListeners.put(channel, chainedListener);
   }

   @Override
   public <T> void registerPacket(Identifier channel, StreamCodec<FriendlyByteBuf, T> payloadCodec) {
      Type<NeoforgePacketWrapper<T>> type = NeoforgePacketWrapper.createType(channel);
      StreamCodec<FriendlyByteBuf, NeoforgePacketWrapper<T>> packetCodec = NeoforgePacketWrapper.wrapCodec(channel, payloadCodec);
      this.getModEventBus().addListener(RegisterPayloadHandlersEvent.class, event -> {
         PayloadRegistrar registrar = event.registrar("1").optional();
         registrar.playToServer(type, packetCodec, (packet, ctx) -> this.getPacketListener(channel).listen((T)packet.payload(), (ServerPlayer)ctx.player()));
      });
   }

   private <T> C2SNetworkApi.PacketListener<T> getPacketListener(Identifier channel) {
      return (C2SNetworkApi.PacketListener<T>)this.packetListeners.getOrDefault(channel, (payload, sender) -> {});
   }

   private IEventBus getModEventBus() {
      return ModLoadingContext.get().getActiveContainer().getEventBus();
   }
}
