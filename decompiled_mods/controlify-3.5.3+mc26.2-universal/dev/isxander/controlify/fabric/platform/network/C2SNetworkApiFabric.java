package dev.isxander.controlify.fabric.platform.network;

import dev.isxander.controlify.platform.network.C2SNetworkApi;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class C2SNetworkApiFabric implements C2SNetworkApi {
   private final Map<Identifier, FabricPacketWrapper<?>> packets = new HashMap<>();

   @Override
   public <T> void registerPacket(Identifier channel, StreamCodec<FriendlyByteBuf, T> codec) {
      this.packets.put(channel, new FabricPacketWrapper(channel, codec, PayloadTypeRegistry.serverboundPlay()));
   }

   @Override
   public <T> void sendPacket(Identifier channel, T packet) {
      ClientPlayNetworking.send(this.createPayload(channel, packet));
   }

   @Override
   public <T> CustomPacketPayload createPayload(Identifier channel, T packet) {
      FabricPacketWrapper<T> packetWrapper = this.getWrapper(channel);
      return packetWrapper.new FabricPacketPayloadWrapper(packet);
   }

   @Override
   public <T> void listenForPacket(Identifier channel, C2SNetworkApi.PacketListener<T> listener) {
      FabricPacketWrapper<T> packetWrapper = this.getWrapper(channel);
      ServerPlayNetworking.registerGlobalReceiver(packetWrapper.type, (packet, context) -> listener.listen(packet.payload, context.player()));
   }

   private <T> FabricPacketWrapper<T> getWrapper(Identifier channel) {
      return (FabricPacketWrapper<T>)this.packets.get(channel);
   }
}
