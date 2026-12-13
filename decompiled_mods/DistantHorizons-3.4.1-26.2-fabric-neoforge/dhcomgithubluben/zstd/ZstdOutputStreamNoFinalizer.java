package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdOutputStreamNoFinalizer extends FilterOutputStream {
   private final long stream;
   private long srcPos = 0L;
   private long dstPos = 0L;
   @NotNull
   private final BufferPool bufferPool;
   @NotNull
   private final ByteBuffer dstByteBuffer;
   private final byte @NotNull [] dst;
   private boolean isClosed = false;
   private boolean closeFrameOnFlush = false;
   private boolean frameClosed = true;
   private boolean frameStarted = false;
   @Nullable
   private ZstdDictCompress active_dict;

   public static native long recommendedCOutSize();

   private static native long createCStream();

   private static native long freeCStream(long var0);

   private native long resetCStream(long var1);

   private native long compressStream(long var1, byte @NotNull [] var3, int var4, byte @NotNull [] var5, int var6);

   private native long flushStream(long var1, byte @NotNull [] var3, int var4);

   private native long endStream(long var1, byte @NotNull [] var3, int var4);

   public ZstdOutputStreamNoFinalizer(@NotNull OutputStream var1, int var2) throws IOException {
      this(var1, NoPool.INSTANCE);
      Zstd.setCompressionLevel(this.stream, var2);
   }

   public ZstdOutputStreamNoFinalizer(@NotNull OutputStream var1) throws IOException {
      this(var1, NoPool.INSTANCE);
   }

   public ZstdOutputStreamNoFinalizer(@NotNull OutputStream var1, @NotNull BufferPool var2, int var3) throws IOException {
      this(var1, var2);
      Zstd.setCompressionLevel(this.stream, var3);
   }

   public ZstdOutputStreamNoFinalizer(@NotNull OutputStream var1, @NotNull BufferPool var2) throws IOException {
      super(var1);
      this.stream = createCStream();
      this.bufferPool = var2;
      this.dstByteBuffer = Zstd.getArrayBackedBuffer(var2, (int)recommendedCOutSize());
      this.dst = this.dstByteBuffer.array();
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setChecksum(boolean var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionChecksums(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setLevel(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionLevel(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setLong(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionLong(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setWorkers(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionWorkers(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setOverlapLog(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionOverlapLog(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setJobSize(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionJobSize(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setTargetLength(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionTargetLength(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setMinMatch(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionMinMatch(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setSearchLog(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionSearchLog(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setChainLog(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionChainLog(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setHashLog(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionHashLog(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setWindowLog(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionWindowLog(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setStrategy(int var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.setCompressionStrategy(this.stream, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setCloseFrameOnFlush(boolean var1) {
      if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      }

      this.closeFrameOnFlush = var1;
      return this;
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setDict(byte @NotNull [] var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      } else if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      } else {
         int var2 = Zstd.loadDictCompress(this.stream, var1, var1.length);
         if (Zstd.isError(var2)) {
            throw new ZstdIOException(var2);
         } else {
            return this;
         }
      }
   }

   @NotNull
   public synchronized ZstdOutputStreamNoFinalizer setDict(@NotNull ZstdDictCompress var1) throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      }

      if (!this.frameClosed) {
         throw new IllegalStateException("Change of parameter on initialized stream");
      }

      if (var1 != null) {
         var1.acquireSharedLock();
      }

      int var2 = Zstd.loadFastDictCompress(this.stream, var1);
      if (Zstd.isError(var2)) {
         if (var1 != null) {
            var1.releaseSharedLock();
         }

         throw new ZstdIOException(var2);
      } else {
         if (this.active_dict != null) {
            this.active_dict.releaseSharedLock();
         }

         this.active_dict = var1;
         return this;
      }
   }

   @Override
   public synchronized void write(byte @NotNull [] var1, int var2, int var3) throws IOException {
      if (var2 < 0 || var3 < 0 || var3 > var1.length - var2) {
         throw new IndexOutOfBoundsException("Requested length " + var3 + " from offset " + var2 + " in buffer of size " + var1.length);
      }

      if (this.isClosed) {
         throw new IOException("StreamClosed");
      }

      if (this.frameClosed) {
         long var4 = this.resetCStream(this.stream);
         if (Zstd.isError(var4)) {
            throw new ZstdIOException(var4);
         }

         this.frameClosed = false;
         this.frameStarted = true;
      }

      int var7 = var2 + var3;
      this.srcPos = var2;

      while (this.srcPos < var7 && !this.isClosed) {
         long var5 = this.compressStream(this.stream, this.dst, this.dst.length, var1, var7);
         if (Zstd.isError(var5)) {
            throw new ZstdIOException(var5);
         }

         if (this.dstPos > 0L) {
            this.out.write(this.dst, 0, (int)this.dstPos);
         }
      }
   }

   @Override
   public void write(int var1) throws IOException {
      byte[] var2 = new byte[]{(byte)var1};
      this.write(var2, 0, 1);
   }

   @Override
   public synchronized void flush() throws IOException {
      if (this.isClosed) {
         throw new IOException("StreamClosed");
      }

      if (!this.frameClosed) {
         long var3;
         if (!this.closeFrameOnFlush) {
            do {
               var3 = this.flushStream(this.stream, this.dst, this.dst.length);
               if (Zstd.isError(var3)) {
                  throw new ZstdIOException(var3);
               }

               this.out.write(this.dst, 0, (int)this.dstPos);
            } while (var3 > 0L && !this.isClosed);
         } else {
            do {
               var3 = this.endStream(this.stream, this.dst, this.dst.length);
               if (Zstd.isError(var3)) {
                  throw new ZstdIOException(var3);
               }

               this.out.write(this.dst, 0, (int)this.dstPos);
            } while (var3 > 0L && !this.isClosed);

            this.frameClosed = true;
         }

         this.out.flush();
      }
   }

   @Override
   public synchronized void close() throws IOException {
      this.close(true);
   }

   public synchronized void closeWithoutClosingParentStream() throws IOException {
      this.close(false);
   }

   private void close(boolean var1) throws IOException {
      if (!this.isClosed) {
         try {
            if (!this.frameStarted) {
               long var2 = this.resetCStream(this.stream);
               if (Zstd.isError(var2)) {
                  throw new ZstdIOException(var2);
               }

               this.frameClosed = false;
            }

            long var7;
            if (!this.frameClosed) {
               do {
                  var7 = this.endStream(this.stream, this.dst, this.dst.length);
                  if (Zstd.isError(var7)) {
                     throw new ZstdIOException(var7);
                  }

                  this.out.write(this.dst, 0, (int)this.dstPos);
               } while (var7 > 0L && !this.isClosed);
            }

            if (var1) {
               this.out.close();
            }
         } finally {
            if (!this.isClosed) {
               if (this.active_dict != null) {
                  this.active_dict.releaseSharedLock();
                  this.active_dict = null;
               }

               this.isClosed = true;
               this.bufferPool.release(this.dstByteBuffer);
               freeCStream(this.stream);
            }
         }
      }
   }

   static {
      Native.load();
   }
}
