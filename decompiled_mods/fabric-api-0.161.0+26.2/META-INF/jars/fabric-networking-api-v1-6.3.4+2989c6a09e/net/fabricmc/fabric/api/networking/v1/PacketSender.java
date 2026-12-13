package net.fabricmc.fabric.api.networking.v1;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface PacketSender {
   Packet<?> createPacket(CustomPacketPayload var1);

   default void sendPacket(Packet<?> packet) {
      this.sendPacket(packet, null);
   }

   default void sendPacket(CustomPacketPayload payload) {
      this.sendPacket(this.createPacket(payload));
   }

   void sendPacket(Packet<?> var1, @Nullable ChannelFutureListener var2);

   default void sendPacket(CustomPacketPayload payload, @Nullable ChannelFutureListener callback) {
      this.sendPacket(this.createPacket(payload), callback);
   }

   void disconnect(Component var1);
}
