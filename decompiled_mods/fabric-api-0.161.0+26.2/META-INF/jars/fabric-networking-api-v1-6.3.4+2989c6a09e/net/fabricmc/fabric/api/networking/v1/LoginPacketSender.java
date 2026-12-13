package net.fabricmc.fabric.api.networking.v1;

import io.netty.channel.ChannelFutureListener;
import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface LoginPacketSender extends PacketSender {
   Packet<?> createPacket(Identifier var1, FriendlyByteBuf var2);

   default void sendPacket(Identifier channel, FriendlyByteBuf buf) {
      Objects.requireNonNull(channel, "Channel cannot be null");
      Objects.requireNonNull(buf, "Payload cannot be null");
      this.sendPacket(this.createPacket(channel, buf));
   }

   default void sendPacket(Identifier channel, FriendlyByteBuf buf, @Nullable ChannelFutureListener callback) {
      Objects.requireNonNull(channel, "Channel cannot be null");
      Objects.requireNonNull(buf, "Payload cannot be null");
      this.sendPacket(this.createPacket(channel, buf), callback);
   }
}
