package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdDirectBufferCompressingStreamNoFinalizer implements Closeable, Flushable {
   @Nullable
   private ByteBuffer target;
   private final long stream;
   private int consumed = 0;
   private int produced = 0;
   private boolean closed = false;
   private boolean initialized = false;
   private int level = Zstd.defaultCompressionLevel();
   private byte @Nullable [] dict = null;
   @Nullable
   private ZstdDictCompress fastDict = null;

   @NotNull
   protected ByteBuffer flushBuffer(@NotNull ByteBuffer var1) throws IOException {
      return var1;
   }

   public ZstdDirectBufferCompressingStreamNoFinalizer(@NotNull ByteBuffer var1, int var2) throws IOException {
      if (!var1.isDirect()) {
         throw new IllegalArgumentException("Target buffer should be a direct buffer");
      }

      this.target = var1;
      this.level = var2;
      this.stream = createCStream();
   }

   public static int recommendedOutputBufferSize() {
      return (int)recommendedCOutSize();
   }

   private static native long recommendedCOutSize();

   private static native long createCStream();

   private static native long freeCStream(long var0);

   private native long initCStream(long var1, int var3);

   private native long initCStreamWithDict(long var1, byte @NotNull [] var3, int var4, int var5);

   private native long initCStreamWithFastDict(long var1, @NotNull ZstdDictCompress var3);

   private native long compressDirectByteBuffer(long var1, @NotNull ByteBuffer var3, int var4, int var5, @NotNull ByteBuffer var6, int var7, int var8);

   private native long flushStream(long var1, @NotNull ByteBuffer var3, int var4, int var5);

   private native long endStream(long var1, @NotNull ByteBuffer var3, int var4, int var5);

   @NotNull
   public ZstdDirectBufferCompressingStreamNoFinalizer setDict(byte @NotNull [] var1) {
      if (this.initialized) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      }

      this.dict = var1;
      this.fastDict = null;
      return this;
   }

   @NotNull
   public ZstdDirectBufferCompressingStreamNoFinalizer setDict(@NotNull ZstdDictCompress var1) {
      if (this.initialized) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      }

      this.dict = null;
      var1.acquireSharedLock();
      if (this.fastDict != null) {
         this.fastDict.releaseSharedLock();
      }

      this.fastDict = var1;
      return this;
   }

   public synchronized void compress(@NotNull ByteBuffer var1) throws IOException {
      if (!var1.isDirect()) {
         throw new IllegalArgumentException("Source buffer should be a direct buffer");
      }

      if (this.closed) {
         throw new IOException("Stream closed");
      }

      if (!this.initialized) {
         long var2 = 0L;
         ZstdDictCompress var4 = this.fastDict;
         if (var4 != null) {
            var2 = this.initCStreamWithFastDict(this.stream, var4);
         } else if (this.dict != null) {
            var2 = this.initCStreamWithDict(this.stream, this.dict, this.dict.length, this.level);
         } else {
            var2 = this.initCStream(this.stream, this.level);
         }

         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         }

         this.initialized = true;
      }

      while (var1.hasRemaining()) {
         ByteBuffer var6 = this.target;
         if (var6 == null || this.closed) {
            throw new IOException("Stream closed");
         }

         if (!var6.hasRemaining()) {
            var6 = this.flushBuffer(var6);
            this.target = var6;
            if (this.closed) {
               throw new IOException("Stream closed");
            }

            if (!var6.isDirect()) {
               throw new IllegalArgumentException("Target buffer should be a direct buffer");
            }

            if (!var6.hasRemaining()) {
               throw new IOException("The target buffer has no more space, even after flushing, and there are still bytes to compress");
            }
         }

         long var3 = this.compressDirectByteBuffer(this.stream, var6, var6.position(), var6.remaining(), var1, var1.position(), var1.remaining());
         if (Zstd.isError(var3)) {
            throw new ZstdIOException(var3);
         }

         ((Buffer)var6).position(var6.position() + this.produced);
         ((Buffer)var1).position(var1.position() + this.consumed);
      }
   }

   @Override
   public synchronized void flush() throws IOException {
      if (this.closed) {
         throw new IOException("Already closed");
      }

      long var1;
      if (this.initialized) {
         do {
            ByteBuffer var3 = this.target;
            if (var3 == null || this.closed) {
               throw new IOException("Stream closed");
            }

            var1 = this.flushStream(this.stream, var3, var3.position(), var3.remaining());
            if (Zstd.isError(var1)) {
               throw new ZstdIOException(var1);
            }

            ((Buffer)var3).position(var3.position() + this.produced);
            var3 = this.flushBuffer(var3);
            this.target = var3;
            if (!var3.isDirect()) {
               throw new IllegalArgumentException("Target buffer should be a direct buffer");
            }

            if (var1 > 0L && !var3.hasRemaining()) {
               throw new IOException("The target buffer has no more space, even after flushing, and there are still bytes to compress");
            }
         } while (var1 > 0L);
      }
   }

   @Override
   public synchronized void close() throws IOException {
      if (!this.closed) {
         try {
            long var1;
            if (this.initialized) {
               do {
                  ByteBuffer var3 = this.target;
                  if (var3 == null || this.closed) {
                     throw new IOException("Stream closed");
                  }

                  var1 = this.endStream(this.stream, var3, var3.position(), var3.remaining());
                  if (Zstd.isError(var1)) {
                     throw new ZstdIOException(var1);
                  }

                  ((Buffer)var3).position(var3.position() + this.produced);
                  var3 = this.flushBuffer(var3);
                  this.target = var3;
                  if (!var3.isDirect()) {
                     throw new IllegalArgumentException("Target buffer should be a direct buffer");
                  }

                  if (var1 > 0L && !var3.hasRemaining()) {
                     throw new IOException("The target buffer has no more space, even after flushing, and there are still bytes to compress");
                  }
               } while (var1 > 0L);
            }
         } finally {
            if (!this.closed) {
               freeCStream(this.stream);
            }

            this.closed = true;
            this.initialized = false;
            this.target = null;
            if (this.fastDict != null) {
               this.fastDict.releaseSharedLock();
            }

            this.fastDict = null;
            this.dict = null;
         }
      }
   }

   static {
      Native.load();
   }
}
