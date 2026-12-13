package net.mezzdev.config.server;

import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;

final class ServerConfigPayloadReassembler {
   static final int MAX_CONCURRENT_MESSAGES = 4;
   static final int MAX_PENDING_BYTES = 2097152;
   static final Duration INCOMPLETE_MESSAGE_TIMEOUT = Duration.ofSeconds(10L);
   private static final long INCOMPLETE_MESSAGE_TIMEOUT_NANOS = INCOMPLETE_MESSAGE_TIMEOUT.toNanos();
   private final Map<Long, ServerConfigPayloadReassembler.Assembly> assemblies = new HashMap<>();
   private int pendingBytes;

   public synchronized Optional<byte[]> accept(byte[] payload) {
      return this.accept(payload, System.nanoTime());
   }

   synchronized Optional<byte[]> accept(byte[] payload, long nowNanos) {
      this.expire(nowNanos);
      ServerConfigPayloadChunker.Fragment fragment = ServerConfigPayloadChunker.parse(payload);
      ServerConfigPayloadReassembler.Assembly assembly = this.assemblies.get(fragment.messageId());
      if (assembly == null) {
         if (this.assemblies.size() >= 4) {
            throw new IllegalArgumentException("Too many incomplete server config messages.");
         }

         if (fragment.totalLength() > 2097152 - this.pendingBytes) {
            throw new IllegalArgumentException("Incomplete server config messages exceed the pending byte limit.");
         }

         assembly = new ServerConfigPayloadReassembler.Assembly(fragment, nowNanos);
         this.assemblies.put(fragment.messageId(), assembly);
         this.pendingBytes = this.pendingBytes + fragment.totalLength();
      } else if (!assembly.metadataMatches(fragment)) {
         this.remove(fragment.messageId());
         throw new IllegalArgumentException("Server config fragments with the same message id have inconsistent metadata.");
      }

      try {
         if (!assembly.accept(fragment)) {
            return Optional.empty();
         }

         byte[] result = assembly.data();
         this.remove(fragment.messageId());
         return Optional.of(result);
      } catch (RuntimeException e) {
         this.remove(fragment.messageId());
         throw e;
      }
   }

   public synchronized void clear() {
      this.assemblies.clear();
      this.pendingBytes = 0;
   }

   synchronized int expire(long nowNanos) {
      int expired = 0;
      Iterator<Entry<Long, ServerConfigPayloadReassembler.Assembly>> iterator = this.assemblies.entrySet().iterator();

      while (iterator.hasNext()) {
         ServerConfigPayloadReassembler.Assembly assembly = iterator.next().getValue();
         if (nowNanos - assembly.createdNanos() >= INCOMPLETE_MESSAGE_TIMEOUT_NANOS) {
            this.pendingBytes = this.pendingBytes - assembly.data().length;
            iterator.remove();
            expired++;
         }
      }

      return expired;
   }

   synchronized Optional<Duration> getTimeUntilNextExpiration(long nowNanos) {
      return this.assemblies.values().stream().mapToLong(ServerConfigPayloadReassembler.Assembly::createdNanos).min().stream().mapToObj(createdNanos -> {
         long elapsedNanos = nowNanos - createdNanos;
         long remainingNanos = Math.max(0L, INCOMPLETE_MESSAGE_TIMEOUT_NANOS - elapsedNanos);
         return Duration.ofNanos(remainingNanos);
      }).findFirst();
   }

   synchronized boolean isEmpty() {
      return this.assemblies.isEmpty();
   }

   synchronized int pendingMessageCount() {
      return this.assemblies.size();
   }

   private void remove(long messageId) {
      ServerConfigPayloadReassembler.Assembly removed = this.assemblies.remove(messageId);
      if (removed != null) {
         this.pendingBytes = this.pendingBytes - removed.data().length;
      }
   }

   private static final class Assembly {
      private final int fragmentCount;
      private final long createdNanos;
      private final byte[] data;
      private final boolean[] receivedFragments;
      private int receivedCount;

      private Assembly(ServerConfigPayloadChunker.Fragment firstFragment, long createdNanos) {
         this.fragmentCount = firstFragment.fragmentCount();
         this.createdNanos = createdNanos;
         this.data = new byte[firstFragment.totalLength()];
         this.receivedFragments = new boolean[this.fragmentCount];
      }

      private boolean metadataMatches(ServerConfigPayloadChunker.Fragment fragment) {
         return fragment.fragmentCount() == this.fragmentCount && fragment.totalLength() == this.data.length;
      }

      private boolean accept(ServerConfigPayloadChunker.Fragment fragment) {
         int fragmentIndex = fragment.fragmentIndex();
         if (this.receivedFragments[fragmentIndex]) {
            throw new IllegalArgumentException("Received a duplicate server config fragment: " + fragmentIndex);
         }

         fragment.copyContentTo(this.data);
         this.receivedFragments[fragmentIndex] = true;
         this.receivedCount++;
         return this.receivedCount == this.fragmentCount;
      }

      private long createdNanos() {
         return this.createdNanos;
      }

      private byte[] data() {
         return this.data;
      }
   }
}
