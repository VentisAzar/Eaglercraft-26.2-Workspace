package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.NoxesiumEntrypoint;
import com.noxcrew.noxesium.api.network.ConnectionProtocolType;
import com.noxcrew.noxesium.api.network.NoxesiumPacket;
import com.noxcrew.noxesium.api.network.json.JsonSerializedPacket;
import com.noxcrew.noxesium.api.network.json.JsonSerializer;
import com.noxcrew.noxesium.api.network.json.JsonSerializerRegistry;
import com.noxcrew.noxesium.api.network.payload.NoxesiumPayloadGroup;
import com.noxcrew.noxesium.api.network.payload.NoxesiumPayloadType;
import com.noxcrew.noxesium.api.nms.serialization.PacketSerializerRegistry;
import com.noxcrew.noxesium.core.fabric.mixin.network.PayloadTypeRegistryExt;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.kyori.adventure.key.Key;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FabricPayloadType<T extends NoxesiumPacket> extends NoxesiumPayloadType<T> {
   public final Type<NoxesiumPayload<T>> type;

   public FabricPayloadType(NoxesiumPayloadGroup group, Key id, Class<T> clazz, boolean clientToServer) {
      super(group, id, clazz, clientToServer);
      this.type = new Type(Identifier.parse(id.asString()));
   }

   public void register(@Nullable NoxesiumEntrypoint entrypoint) {
      if (this.clientToServer) {
         PayloadTypeRegistry.serverboundPlay().register(this.type, this.getStreamCodec());
      } else {
         PayloadTypeRegistry.clientboundPlay().register(this.type, this.getStreamCodec());
      }

      super.register(entrypoint);
   }

   public void unregister() {
      super.unregister();
      if (this.clientToServer) {
         unregisterPacket(PayloadTypeRegistry.serverboundPlay(), this.type.id());
      } else {
         unregisterPacket(PayloadTypeRegistry.clientboundPlay(), this.type.id());
      }
   }

   public void bind(ConnectionProtocolType protocolType) {
      super.bind(protocolType);
      if (!this.clientToServer) {
         ClientPlayNetworking.registerReceiver(this.type, new FabricPacketHandler());
      }
   }

   public void unbind(ConnectionProtocolType protocolType) {
      super.unbind(protocolType);
      if (!this.clientToServer) {
         ClientPlayNetworking.unregisterReceiver(this.type.id());
      }
   }

   private StreamCodec<RegistryFriendlyByteBuf, NoxesiumPayload<T>> getStreamCodec() {
      final FabricPayloadType<T> payloadType = this;
      if (payloadType.jsonSerialized) {
         final JsonSerializer serializer = JsonSerializerRegistry.getInstance()
            .getSerializer(((JsonSerializedPacket)payloadType.clazz.getAnnotation(JsonSerializedPacket.class)).value());
         return new StreamCodec<RegistryFriendlyByteBuf, NoxesiumPayload<T>>() {
            @NotNull
            public NoxesiumPayload<T> decode(RegistryFriendlyByteBuf buffer) {
               return new NoxesiumPayload<>(payloadType, (T)serializer.decode(buffer.readUtf(), payloadType.clazz));
            }

            public void encode(RegistryFriendlyByteBuf buffer, NoxesiumPayload<T> payload) {
               buffer.writeUtf(serializer.encode(payload.value(), payloadType.clazz));
            }
         };
      } else {
         final StreamCodec<RegistryFriendlyByteBuf, T> codec = PacketSerializerRegistry.getSerializers(payloadType.typeClass());
         return new StreamCodec<RegistryFriendlyByteBuf, NoxesiumPayload<T>>() {
            @NotNull
            public NoxesiumPayload<T> decode(RegistryFriendlyByteBuf buffer) {
               return new NoxesiumPayload<>(payloadType, (T)codec.decode(buffer));
            }

            public void encode(RegistryFriendlyByteBuf buffer, NoxesiumPayload<T> payload) {
               codec.encode(buffer, payload.value());
            }
         };
      }
   }

   private static void unregisterPacket(PayloadTypeRegistry<?> registry, Identifier id) {
      ((PayloadTypeRegistryExt)registry).getPacketTypes().remove(id);
   }
}
