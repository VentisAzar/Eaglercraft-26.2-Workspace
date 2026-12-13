package net.mezzdev.config.minecraft.network;

import net.mezzdev.config.server.ServerConfigSyncChunkPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;

public record SyncPacket(byte[] payload) implements CustomPacketPayload {
   public static final Type<SyncPacket> TYPE = new Type(PacketIds.create("server_config_sync"));
   public static final StreamCodec<RegistryFriendlyByteBuf, SyncPacket> STREAM_CODEC = StreamCodec.ofMember(SyncPacket::write, SyncPacket::new);

   public SyncPacket {
      payload = new ServerConfigSyncChunkPayload(payload).payload();
   }

   private SyncPacket(RegistryFriendlyByteBuf buffer) {
      this(buffer.readByteArray(30745));
   }

   private void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeByteArray(this.payload);
   }

   byte[] payloadInternal() {
      return this.payload;
   }

   public byte[] payload() {
      return (byte[])this.payload.clone();
   }

   public ServerConfigSyncChunkPayload toPayload() {
      return new ServerConfigSyncChunkPayload(this.payload);
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
