package dev.isxander.controlify.neoforge.platform.network;

import dev.isxander.controlify.platform.Environment;
import dev.isxander.controlify.platform.main.PlatformMainUtil;
import dev.isxander.controlify.platform.network.S2CNetworkApi;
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
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class S2CNetworkApiNeoforge implements S2CNetworkApi {
   private final Map<Identifier, S2CNetworkApi.PacketListener<?>> packetListeners = new HashMap<>();

   @Override
   public <T> void sendPacket(ServerPlayer recipient, Identifier channel, T packet) {
      PacketDistributor.sendToPlayer(recipient, new NeoforgePacketWrapper(channel, packet), new CustomPacketPayload[0]);
   }

   @Override
   public <T> void listenForPacket(Identifier channel, S2CNetworkApi.PacketListener<T> listener) {
      S2CNetworkApi.PacketListener<T> existingListener = this.getPacketListener(channel);
      S2CNetworkApi.PacketListener<T> chainedListener = payload -> {
         existingListener.listen(payload);
         listener.listen(payload);
      };
      this.packetListeners.put(channel, chainedListener);
   }

   @Override
   public <T> void registerPacket(Identifier channel, StreamCodec<FriendlyByteBuf, T> payloadCodec) {
      Type<NeoforgePacketWrapper<T>> type = NeoforgePacketWrapper.createType(channel);
      StreamCodec<FriendlyByteBuf, NeoforgePacketWrapper<T>> packetCodec = NeoforgePacketWrapper.wrapCodec(channel, payloadCodec);
      this.getModEventBus().addListener(RegisterPayloadHandlersEvent.class, event -> {
         PayloadRegistrar registrar = event.registrar("1").optional();
         registrar.playToClient(type, packetCodec);
      });
      if (PlatformMainUtil.getEnv() == Environment.CLIENT) {
         this.getModEventBus()
            .addListener(
               RegisterClientPayloadHandlersEvent.class,
               event -> event.register(type, (packet, var3x) -> this.getPacketListener(channel).listen(packet.payload()))
            );
      }
   }

   private <T> S2CNetworkApi.PacketListener<T> getPacketListener(Identifier channel) {
      return (S2CNetworkApi.PacketListener<T>)this.packetListeners.getOrDefault(channel, payload -> {});
   }

   private IEventBus getModEventBus() {
      return ModLoadingContext.get().getActiveContainer().getEventBus();
   }
}
