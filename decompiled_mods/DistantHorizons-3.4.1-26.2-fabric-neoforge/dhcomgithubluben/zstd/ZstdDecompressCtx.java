package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdDecompressCtx extends AutoCloseBase {
   private long nativePtr = 0L;
   @Nullable
   private ZstdDictDecompress decompression_dict = null;

   private static native long init();

   private static native void free(long var0);

   public ZstdDecompressCtx() {
      this.nativePtr = init();
      if (0L == this.nativePtr) {
         throw new IllegalStateException("ZSTD_createDeCompressCtx failed");
      }

      this.storeFence();
   }

   @Override
   void doClose() {
      if (this.nativePtr != 0L) {
         free(this.nativePtr);
         this.nativePtr = 0L;
      }

      if (this.decompression_dict != null) {
         this.decompression_dict.releaseSharedLock();
         this.decompression_dict = null;
      }
   }

   @NotNull
   public ZstdDecompressCtx setMagicless(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      Zstd.setDecompressionMagicless(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   @NotNull
   public ZstdDecompressCtx setLongMax(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setDecompressionLongMax(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdDecompressCtx loadDict(@Nullable ZstdDictDecompress var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      if (var1 != null) {
         var1.acquireSharedLock();
      }

      try {
         long var2 = loadDDictFast0(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }

         if (this.decompression_dict != null) {
            this.decompression_dict.releaseSharedLock();
         }

         this.decompression_dict = var1;
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   private static native long loadDDictFast0(long var0, @Nullable ZstdDictDecompress var2);

   @NotNull
   public ZstdDecompressCtx loadDict(byte @Nullable [] var1) {
      return this.loadDict(var1, ZstdDictContentType.AUTO);
   }

   @NotNull
   public ZstdDecompressCtx loadDict(byte @Nullable [] var1, @NotNull ZstdDictContentType var2) {
      java.util.Objects.requireNonNull(var2, "type");
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var3 = loadDDict0(this.nativePtr, var1, var2.value());
         if (Zstd.isError(var3)) {
            throw new ZstdException(var3);
         }

         if (this.decompression_dict != null) {
            this.decompression_dict.releaseSharedLock();
            this.decompression_dict = null;
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   private static native long loadDDict0(long var0, byte @Nullable [] var2, int var3);

   public void reset() {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var1 = reset0(this.nativePtr);
         if (Zstd.isError(var1)) {
            throw new ZstdException(var1);
         }

         if (this.decompression_dict != null) {
            this.decompression_dict.releaseSharedLock();
            this.decompression_dict = null;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long reset0(long var0);

   private void ensureOpen() {
      if (this.nativePtr == 0L) {
         throw new IllegalStateException("Decompression context is closed");
      }
   }

   public boolean decompressByteBufferStream(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2) {
      this.ensureOpen();
      if (var1.isReadOnly()) {
         throw new IllegalArgumentException("dst must be writable");
      }

      if (!var1.isDirect() && !var1.hasArray()) {
         throw new IllegalArgumentException("dst must be a direct or array-backed buffer");
      }

      if (!var2.isDirect() && !var2.hasArray()) {
         throw new IllegalArgumentException("src must be a direct or array-backed buffer");
      }

      this.acquireSharedLock();

      try {
         long var3;
         if (var1.isDirect()) {
            if (var2.isDirect()) {
               var3 = decompressDirectByteBufferStream0(this.nativePtr, var1, var1.position(), var1.limit(), var2, var2.position(), var2.limit());
            } else {
               var3 = decompressByteArrayToDirectByteBufferStream0(
                  this.nativePtr, var1, var1.position(), var1.limit(), var2.array(), var2.arrayOffset(), var2.position(), var2.limit()
               );
            }
         } else if (var2.isDirect()) {
            var3 = decompressDirectByteBufferToByteArrayStream0(
               this.nativePtr, var1.array(), var1.arrayOffset(), var1.position(), var1.limit(), var2, var2.position(), var2.limit()
            );
         } else {
            var3 = decompressByteArrayStream0(
               this.nativePtr, var1.array(), var1.arrayOffset(), var1.position(), var1.limit(), var2.array(), var2.arrayOffset(), var2.position(), var2.limit()
            );
         }

         return updateStreamPositions(var3, var1, var2);
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long decompressByteArrayToDirectByteBufferStream0(
      long var0, @NotNull ByteBuffer var2, int var3, int var4, byte @NotNull [] var5, int var6, int var7, int var8
   );

   private static native long decompressDirectByteBufferToByteArrayStream0(
      long var0, byte @NotNull [] var2, int var3, int var4, int var5, @NotNull ByteBuffer var6, int var7, int var8
   );

   private static native long decompressByteArrayStream0(
      long var0, byte @NotNull [] var2, int var3, int var4, int var5, byte @NotNull [] var6, int var7, int var8, int var9
   );

   public boolean decompressDirectByteBufferStream(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var3 = decompressDirectByteBufferStream0(this.nativePtr, var1, var1.position(), var1.limit(), var2, var2.position(), var2.limit());
         return updateStreamPositions(var3, var1, var2);
      } finally {
         this.releaseSharedLock();
      }
   }

   private static boolean updateStreamPositions(long var0, @NotNull ByteBuffer var2, @NotNull ByteBuffer var3) {
      if ((var0 & 2147483648L) != 0L) {
         long var4 = -(var0 & 255L);
         throw new ZstdException(var4, Zstd.getErrorName(var4));
      } else {
         ((Buffer)var3).position((int)(var0 & 2147483647L));
         ((Buffer)var2).position((int)(var0 >>> 32) & 2147483647);
         return var0 >>> 63 == 1L;
      }
   }

   private static native long decompressDirectByteBufferStream0(
      long var0, @NotNull ByteBuffer var2, int var3, int var4, @NotNull ByteBuffer var5, int var6, int var7
   );

   public int decompressDirectByteBuffer(@NotNull ByteBuffer var1, int var2, int var3, @NotNull ByteBuffer var4, int var5, int var6) {
      this.ensureOpen();
      if (!var4.isDirect()) {
         throw new IllegalArgumentException("srcBuff must be a direct buffer");
      }

      if (!var1.isDirect()) {
         throw new IllegalArgumentException("dstBuff must be a direct buffer");
      }

      Objects.checkFromIndexSize(var5, var6, var4.limit());
      Objects.checkFromIndexSize(var2, var3, var1.limit());
      this.acquireSharedLock();

      try {
         long var7 = decompressDirectByteBuffer0(this.nativePtr, var1, var2, var3, var4, var5, var6);
         if (Zstd.isError(var7)) {
            throw new ZstdException(var7);
         } else if (var7 > 2147483647L) {
            throw new ZstdException(Zstd.errGeneric(), "Output size is greater than MAX_INT");
         } else {
            return (int)var7;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long decompressDirectByteBuffer0(long var0, @NotNull ByteBuffer var2, int var3, int var4, @NotNull ByteBuffer var5, int var6, int var7);

   public int decompressByteArray(byte @NotNull [] var1, int var2, int var3, byte @NotNull [] var4, int var5, int var6) {
      Objects.checkFromIndexSize(var5, var6, var4.length);
      Objects.checkFromIndexSize(var2, var3, var1.length);
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var7 = decompressByteArray0(this.nativePtr, var1, var2, var3, var4, var5, var6);
         if (Zstd.isError(var7)) {
            throw new ZstdException(var7);
         } else if (var7 > 2147483647L) {
            throw new ZstdException(Zstd.errGeneric(), "Output size is greater than MAX_INT");
         } else {
            return (int)var7;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long decompressByteArray0(long var0, byte @NotNull [] var2, int var3, int var4, byte @NotNull [] var5, int var6, int var7);

   public int decompressByteArrayToDirectByteBuffer(@NotNull ByteBuffer var1, int var2, int var3, byte @NotNull [] var4, int var5, int var6) {
      if (!var1.isDirect()) {
         throw new IllegalArgumentException("dstBuff must be a direct buffer");
      }

      Objects.checkFromIndexSize(var5, var6, var4.length);
      Objects.checkFromIndexSize(var2, var3, var1.limit());
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var7 = decompressByteArrayToDirectByteBuffer0(this.nativePtr, var1, var2, var3, var4, var5, var6);
         if (Zstd.isError(var7)) {
            throw new ZstdException(var7);
         } else if (var7 > 2147483647L) {
            throw new ZstdException(Zstd.errGeneric(), "Output size is greater than MAX_INT");
         } else {
            return (int)var7;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long decompressByteArrayToDirectByteBuffer0(
      long var0, @NotNull ByteBuffer var2, int var3, int var4, byte @NotNull [] var5, int var6, int var7
   );

   public int decompressDirectByteBufferToByteArray(byte @NotNull [] var1, int var2, int var3, @NotNull ByteBuffer var4, int var5, int var6) {
      if (!var4.isDirect()) {
         throw new IllegalArgumentException("srcBuff must be a direct buffer");
      }

      Objects.checkFromIndexSize(var5, var6, var4.limit());
      Objects.checkFromIndexSize(var2, var3, var1.length);
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var7 = decompressDirectByteBufferToByteArray0(this.nativePtr, var1, var2, var3, var4, var5, var6);
         if (Zstd.isError(var7)) {
            throw new ZstdException(var7);
         } else if (var7 > 2147483647L) {
            throw new ZstdException(Zstd.errGeneric(), "Output size is greater than MAX_INT");
         } else {
            return (int)var7;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long decompressDirectByteBufferToByteArray0(
      long var0, byte @NotNull [] var2, int var3, int var4, @NotNull ByteBuffer var5, int var6, int var7
   );

   public int decompress(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2) throws ZstdException {
      int var3 = this.decompressDirectByteBuffer(var1, var1.position(), var1.limit() - var1.position(), var2, var2.position(), var2.limit() - var2.position());
      ((Buffer)var2).position(var2.limit());
      ((Buffer)var1).position(var1.position() + var3);
      return var3;
   }

   public int decompress(@NotNull ByteBuffer var1, byte @NotNull [] var2) throws ZstdException {
      int var3 = this.decompressByteArrayToDirectByteBuffer(var1, var1.position(), var1.limit() - var1.position(), var2, 0, var2.length);
      ((Buffer)var1).position(var1.position() + var3);
      return var3;
   }

   public int decompress(byte @NotNull [] var1, @NotNull ByteBuffer var2) throws ZstdException {
      int var3 = this.decompressDirectByteBufferToByteArray(var1, 0, var1.length, var2, var2.position(), var2.limit() - var2.position());
      ((Buffer)var2).position(var2.limit());
      return var3;
   }

   @NotNull
   public ByteBuffer decompress(@NotNull ByteBuffer var1, int var2) throws ZstdException {
      ByteBuffer var3 = ByteBuffer.allocateDirect(var2);
      int var4 = this.decompressDirectByteBuffer(var3, 0, var2, var1, var1.position(), var1.limit() - var1.position());
      ((Buffer)var1).position(var1.limit());
      return var3;
   }

   public int decompress(byte @NotNull [] var1, byte @NotNull [] var2) {
      return this.decompressByteArray(var1, 0, var1.length, var2, 0, var2.length);
   }

   public byte @NotNull [] decompress(byte @NotNull [] var1, int var2) throws ZstdException {
      return this.decompress(var1, 0, var1.length, var2);
   }

   public byte @NotNull [] decompress(byte @NotNull [] var1, int var2, int var3, int var4) throws ZstdException {
      if (var4 < 0) {
         throw new ZstdException(Zstd.errGeneric(), "Original size should not be negative");
      }

      byte[] var5 = new byte[var4];
      int var6 = this.decompressByteArray(var5, 0, var5.length, var1, var2, var3);
      return var6 != var4 ? Arrays.copyOfRange(var5, 0, var6) : var5;
   }

   static {
      Native.load();
   }
}
