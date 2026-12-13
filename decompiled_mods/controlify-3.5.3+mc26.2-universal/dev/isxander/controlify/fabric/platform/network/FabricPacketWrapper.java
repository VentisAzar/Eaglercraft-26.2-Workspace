package dev.isxander.controlify.fabric.platform.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class FabricPacketWrapper<T> {
   public final Type<FabricPacketWrapper<T>.FabricPacketPayloadWrapper> type;

   public FabricPacketWrapper(Identifier channel, StreamCodec<FriendlyByteBuf, T> codec, PayloadTypeRegistry<? extends FriendlyByteBuf> registry) {
      this.type = new Type(channel);
      StreamCodec<FriendlyByteBuf, FabricPacketWrapper<T>.FabricPacketPayloadWrapper> streamCodec = StreamCodec.of(
         (buf, wrapper) -> codec.encode(buf, wrapper.payload), buf -> new FabricPacketWrapper.FabricPacketPayloadWrapper(codec.decode(buf))
      );
      registry.register(this.type, streamCodec);
   }

   public class FabricPacketPayloadWrapper implements CustomPacketPayload {
      public final T payload;

      public FabricPacketPayloadWrapper(T payload) {
         this.payload = payload;
      }

      @NotNull
      public Type<? extends CustomPacketPayload> type() {
         return FabricPacketWrapper.this.type;
      }
   }
}
