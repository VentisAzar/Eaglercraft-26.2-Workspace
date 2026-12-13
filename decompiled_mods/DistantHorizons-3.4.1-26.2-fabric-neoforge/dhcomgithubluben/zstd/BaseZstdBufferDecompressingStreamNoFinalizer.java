package dhcomgithubluben.zstd;

import java.io.Closeable;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class BaseZstdBufferDecompressingStreamNoFinalizer implements Closeable {
   protected long stream;
   @Nullable
   protected ByteBuffer source;
   protected boolean closed = false;
   private boolean finishedFrame = false;
   private boolean streamEnd = false;
   @Nullable
   private ZstdDictDecompress active_dict;
   int consumed;
   int produced;

   BaseZstdBufferDecompressingStreamNoFinalizer(@NotNull ByteBuffer var1) {
      this.source = var1;
   }

   @NotNull
   protected ByteBuffer refill(@NotNull ByteBuffer var1) {
      return var1;
   }

   public boolean hasRemaining() {
      return this.source != null && !this.closed && !this.streamEnd && (this.source.hasRemaining() || !this.finishedFrame);
   }

   @NotNull
   public synchronized BaseZstdBufferDecompressingStreamNoFinalizer setDict(byte @NotNull [] var1) throws IOException {
      java.util.Objects.requireNonNull(var1, "dict");
      if (this.closed) {
         throw new IOException("Stream closed");
      } else {
         long var2 = Zstd.loadDictDecompress(this.stream, var1, var1.length);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized BaseZstdBufferDecompressingStreamNoFinalizer setDict(@NotNull ZstdDictDecompress var1) throws IOException {
      java.util.Objects.requireNonNull(var1, "dict");
      if (this.closed) {
         throw new IOException("Stream closed");
      }

      var1.acquireSharedLock();
      long var2 = Zstd.loadFastDictDecompress(this.stream, var1);
      if (Zstd.isError(var2)) {
         var1.releaseSharedLock();
         throw new ZstdIOException(var2);
      }

      if (this.active_dict != null) {
         this.active_dict.releaseSharedLock();
      }

      this.active_dict = var1;
      return this;
   }

   @NotNull
   public synchronized BaseZstdBufferDecompressingStreamNoFinalizer setLongMax(int var1) throws IOException {
      if (this.closed) {
         throw new IOException("Stream closed");
      } else {
         long var2 = Zstd.setDecompressionLongMax(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   synchronized int readInternal(@NotNull ByteBuffer var1, boolean var2) throws IOException {
      if (this.closed) {
         throw new IOException("Stream closed");
      }

      if (var1.isReadOnly()) {
         throw new IllegalArgumentException("Target buffer should be writable");
      }

      if (this.streamEnd) {
         return 0;
      }

      ByteBuffer var3 = this.source;
      if (var3 == null) {
         throw new IOException("Stream closed");
      }

      long var4 = this.decompressStream(this.stream, var1, var1.position(), var1.remaining(), var3, var3.position(), var3.remaining());
      if (Zstd.isError(var4)) {
         throw new ZstdIOException(var4);
      }

      ((Buffer)var3).position(var3.position() + this.consumed);
      ((Buffer)var1).position(var1.position() + this.produced);
      if (!var3.hasRemaining()) {
         var3 = this.refill(var3);
         this.source = var3;
         if (!var2 && var3.isDirect()) {
            throw new IllegalArgumentException("Source buffer should be a non-direct buffer");
         }

         if (var2 && !var3.isDirect()) {
            throw new IllegalArgumentException("Source buffer should be a direct buffer");
         }
      }

      this.finishedFrame = var4 == 0L;
      if (this.finishedFrame) {
         this.streamEnd = !var3.hasRemaining();
      }

      return this.produced;
   }

   @Override
   public synchronized void close() {
      if (!this.closed) {
         try {
            this.freeDStream(this.stream);
         } finally {
            this.closed = true;
            this.source = null;
            if (this.active_dict != null) {
               this.active_dict.releaseSharedLock();
               this.active_dict = null;
            }
         }
      }
   }

   public abstract int read(@NotNull ByteBuffer var1) throws IOException;

   abstract long createDStream();

   abstract long freeDStream(long var1);

   abstract long initDStream(long var1);

   abstract long decompressStream(long var1, @NotNull ByteBuffer var3, int var4, int var5, @NotNull ByteBuffer var6, int var7, int var8);
}
