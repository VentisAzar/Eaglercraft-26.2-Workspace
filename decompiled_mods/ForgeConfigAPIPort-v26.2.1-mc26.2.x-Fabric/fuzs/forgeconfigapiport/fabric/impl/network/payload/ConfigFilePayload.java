package fuzs.forgeconfigapiport.fabric.impl.network.payload;

import fuzs.forgeconfigapiport.impl.ForgeConfigAPIPort;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record ConfigFilePayload(String fileName, byte[] contents) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, byte[]> UNBOUNDED_BYTE_ARRAY = new StreamCodec<FriendlyByteBuf, byte[]>() {
      public byte[] decode(FriendlyByteBuf buf) {
         return buf.readByteArray();
      }

      public void encode(FriendlyByteBuf buf, byte[] data) {
         buf.writeByteArray(data);
      }
   };
   public static final Type<ConfigFilePayload> TYPE = new Type(ForgeConfigAPIPort.id("config_file"));
   public static final StreamCodec<FriendlyByteBuf, ConfigFilePayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8, ConfigFilePayload::fileName, UNBOUNDED_BYTE_ARRAY, ConfigFilePayload::contents, ConfigFilePayload::new
   );

   public Type<ConfigFilePayload> type() {
      return TYPE;
   }
}
