package net.mezzdev.config.server;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import net.mezzdev.config.util.ErrorUtil;

final class ServerConfigPayloadChunker {
   static final int MAX_REASSEMBLED_PAYLOAD_LENGTH = 1048576;
   static final int MAX_FRAGMENT_COUNT = 64;
   static final int MAX_CHUNK_DATA_LENGTH = 30720;
   private static final int MAGIC = ByteBuffer.wrap("MZCF".getBytes(StandardCharsets.US_ASCII)).getInt();
   private static final int HEADER_LENGTH = 25;
   static final int MAX_NETWORK_PAYLOAD_LENGTH = 30745;
   private static final AtomicLong NEXT_MESSAGE_ID = new AtomicLong();

   private ServerConfigPayloadChunker() {
   }

   static List<byte[]> split(byte[] data) {
      long messageId = NEXT_MESSAGE_ID.updateAndGet(ServerConfigPayloadChunker::getNextMessageId);
      return split(data, messageId);
   }

   static List<byte[]> split(byte[] data, long messageId) {
      data = ErrorUtil.checkNotNull(data, "data");
      if (data.length > 1048576) {
         throw new IllegalArgumentException("Server config payload exceeds the maximum length of 1048576 bytes: " + data.length);
      }

      if (messageId <= 0L) {
         throw new IllegalArgumentException("messageId must be positive.");
      }

      int fragmentCount = Math.max(1, (data.length + 30720 - 1) / 30720);
      if (fragmentCount > 64) {
         throw new IllegalArgumentException("Server config payload requires too many fragments: " + fragmentCount);
      }

      List<byte[]> chunks = new ArrayList<>(fragmentCount);

      for (int fragmentIndex = 0; fragmentIndex < fragmentCount; fragmentIndex++) {
         int offset = fragmentIndex * 30720;
         int contentLength = Math.min(30720, data.length - offset);
         byte[] chunk = new byte[25 + contentLength];
         ByteBuffer header = ByteBuffer.wrap(chunk);
         header.putInt(MAGIC);
         header.put((byte)1);
         header.putLong(messageId);
         header.putInt(fragmentIndex);
         header.putInt(fragmentCount);
         header.putInt(data.length);
         System.arraycopy(data, offset, chunk, 25, contentLength);
         chunks.add(chunk);
      }

      return List.copyOf(chunks);
   }

   static byte[] validateAndCopy(byte[] payload) {
      payload = ErrorUtil.checkNotNull(payload, "payload");
      parse(payload);
      return (byte[])payload.clone();
   }

   static ServerConfigPayloadChunker.Fragment parse(byte[] payload) {
      payload = ErrorUtil.checkNotNull(payload, "payload");
      if (payload.length >= 25 && payload.length <= 30745) {
         ByteBuffer header = ByteBuffer.wrap(payload);
         int magic = header.getInt();
         if (magic != MAGIC) {
            throw new IllegalArgumentException("Invalid server config fragment magic.");
         }

         byte version = header.get();
         if (version != 1) {
            throw new IllegalArgumentException("Unsupported server config fragment version: " + version);
         }

         long messageId = header.getLong();
         int fragmentIndex = header.getInt();
         int fragmentCount = header.getInt();
         int totalLength = header.getInt();
         if (messageId <= 0L) {
            throw new IllegalArgumentException("Invalid server config message id: " + messageId);
         }

         if (fragmentCount < 1 || fragmentCount > 64) {
            throw new IllegalArgumentException("Invalid server config fragment count: " + fragmentCount);
         }

         if (fragmentIndex < 0 || fragmentIndex >= fragmentCount) {
            throw new IllegalArgumentException("Invalid server config fragment index: " + fragmentIndex);
         }

         if (totalLength >= 0 && totalLength <= 1048576) {
            int expectedFragmentCount = Math.max(1, (totalLength + 30720 - 1) / 30720);
            if (fragmentCount != expectedFragmentCount) {
               throw new IllegalArgumentException("Server config fragment count does not match its declared message length.");
            } else {
               int contentLength = payload.length - 25;
               int expectedContentLength = Math.min(30720, totalLength - fragmentIndex * 30720);
               if (contentLength != expectedContentLength) {
                  throw new IllegalArgumentException("Server config fragment length does not match its index and declared message length.");
               } else {
                  return new ServerConfigPayloadChunker.Fragment(messageId, fragmentIndex, fragmentCount, totalLength, payload, 25, contentLength);
               }
            }
         } else {
            throw new IllegalArgumentException("Invalid server config message length: " + totalLength);
         }
      } else {
         throw new IllegalArgumentException("Invalid server config fragment length: " + payload.length);
      }
   }

   private static long getNextMessageId(long current) {
      return current == Long.MAX_VALUE ? 1L : current + 1L;
   }

   record Fragment(long messageId, int fragmentIndex, int fragmentCount, int totalLength, byte[] payload, int contentOffset, int contentLength) {
      void copyContentTo(byte[] destination) {
         int destinationOffset = this.fragmentIndex * 30720;
         System.arraycopy(this.payload, this.contentOffset, destination, destinationOffset, this.contentLength);
      }
   }
}
