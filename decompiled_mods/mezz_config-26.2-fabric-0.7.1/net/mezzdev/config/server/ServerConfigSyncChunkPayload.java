package net.mezzdev.config.server;

public record ServerConfigSyncChunkPayload(byte[] payload) {
   public static final int MAX_NETWORK_PAYLOAD_LENGTH = 30745;

   public ServerConfigSyncChunkPayload {
      payload = ServerConfigPayloadChunker.validateAndCopy(payload);
   }

   byte[] payloadInternal() {
      return this.payload;
   }

   public byte[] payload() {
      return (byte[])this.payload.clone();
   }
}
