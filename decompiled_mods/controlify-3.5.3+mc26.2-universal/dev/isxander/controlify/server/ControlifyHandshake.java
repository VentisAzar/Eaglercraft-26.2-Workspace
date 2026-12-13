package dev.isxander.controlify.server;

import com.mojang.logging.LogUtils;
import dev.isxander.controlify.platform.client.PlatformClientUtil;
import dev.isxander.controlify.platform.main.PlatformMainUtil;
import dev.isxander.controlify.utils.CUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class ControlifyHandshake {
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final int PROTOCOL_VERSION = 2;
   public static final Identifier HANDSHAKE_CHANNEL = CUtil.rl("handshake");
   private static final StreamCodec<FriendlyByteBuf, ControlifyHandshake.HandshakePacket> handshakePacketCodec = StreamCodec.of(
      (buf, packet) -> buf.writeInt(packet.protocolVersion()), buf -> new ControlifyHandshake.HandshakePacket(buf.readInt())
   );

   public static void setupOnServer() {
      PlatformMainUtil.setupServersideHandshake(
         HANDSHAKE_CHANNEL,
         handshakePacketCodec,
         handshakePacketCodec,
         () -> new ControlifyHandshake.HandshakePacket(2),
         (packet, handler) -> {
            if (packet != null) {
               if (packet.protocolVersion() > 2) {
                  handler.disconnect(
                     Component.literal("Server has an old version of Controlify installed and is incompatible with this client.").withStyle(ChatFormatting.RED)
                  );
               } else if (packet.protocolVersion() < 2) {
                  handler.disconnect(
                     Component.literal("Client has an old version of Controlify installed and is incompatible with this server.").withStyle(ChatFormatting.RED)
                  );
               }
            }
         }
      );
   }

   public static void setupOnClient() {
      PlatformClientUtil.setupClientsideHandshake(
         HANDSHAKE_CHANNEL, handshakePacketCodec, handshakePacketCodec, var0 -> new ControlifyHandshake.HandshakePacket(2)
      );
   }

   private record HandshakePacket(int protocolVersion) {
   }
}
