package com.seibel.distanthorizons.common;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.network.event.internal.IncompatibleMessageInternalEvent;
import com.seibel.distanthorizons.core.network.event.internal.ProtocolErrorInternalEvent;
import com.seibel.distanthorizons.core.network.messages.AbstractNetworkMessage;
import com.seibel.distanthorizons.core.network.messages.MessageRegistry;
import com.seibel.distanthorizons.core.network.messages.base.CloseReasonMessage;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IPluginPacketSender;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IServerPlayerWrapper;
import io.netty.buffer.ByteBufUtil;
import java.io.IOException;
import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractPluginPacketSender implements IPluginPacketSender {
   private static final DhLogger LOGGER = new DhLoggerBuilder().fileLevelConfig(Config.Common.Logging.logNetworkEventToFile).build();
   public static final Identifier WRAPPER_PACKET_RESOURCE = Identifier.fromNamespaceAndPath("distant_horizons", "msg");
   private final boolean forgeByteInProtocolVersion;

   public AbstractPluginPacketSender() {
      this(false);
   }

   public AbstractPluginPacketSender(boolean forgeByteInProtocolVersion) {
      this.forgeByteInProtocolVersion = forgeByteInProtocolVersion;
   }

   @Override
   public final void sendToClient(IServerPlayerWrapper serverPlayer, AbstractNetworkMessage message) {
      this.sendToClient((ServerPlayer)serverPlayer.getWrappedMcObject(), message);
   }

   public abstract void sendToClient(ServerPlayer var1, AbstractNetworkMessage var2);

   @Override
   public abstract void sendToServer(AbstractNetworkMessage var1);

   public AbstractNetworkMessage decodeMessage(FriendlyByteBuf in) {
      AbstractNetworkMessage message = null;

      try {
         in.markReaderIndex();
         int protocolVersion = this.forgeByteInProtocolVersion ? in.readByte() : in.readShort();
         if (protocolVersion != 17) {
            return new IncompatibleMessageInternalEvent(protocolVersion);
         } else {
            message = MessageRegistry.INSTANCE.createMessage(in.readUnsignedShort());
            message.decode(in);
            if (in.isReadable()) {
               throw new IOException("Buffer has not been fully read");
            } else {
               return message;
            }
         }
      } catch (Exception e) {
         in.resetReaderIndex();
         LOGGER.error("Failed to decode message", e);
         LOGGER.error("Buffer: [" + in + "]");
         LOGGER.error("Buffer contents: [" + ByteBufUtil.hexDump(in) + "]");
         return new ProtocolErrorInternalEvent(e, message, true);
      } finally {
         in.readerIndex(in.writerIndex());
      }
   }

   public void encodeMessage(FriendlyByteBuf out, AbstractNetworkMessage message) {
      Objects.requireNonNull(message);
      if (this.forgeByteInProtocolVersion) {
         out.writeByte(17);
      } else {
         out.writeShort(17);
      }

      try {
         out.markWriterIndex();
         out.writeShort(MessageRegistry.INSTANCE.getMessageId(message));
         message.encode(out);
      } catch (Exception e) {
         LOGGER.error("Failed to encode message", e);
         LOGGER.error("Message: [" + message + "]");
         message.getSession().tryHandleMessage(new ProtocolErrorInternalEvent(e, message, false));
         out.resetWriterIndex();
         message = new CloseReasonMessage("Internal error on other side");
         out.writeShort(MessageRegistry.INSTANCE.getMessageId(message));
         message.encode(out);
      }
   }
}
