package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdCompressCtx extends AutoCloseBase {
   private long nativePtr = 0L;
   @Nullable
   private ZstdDictCompress compression_dict = null;
   @Nullable
   private SequenceProducer seqprod = null;
   private long seqprod_state = 0L;

   private static native long init();

   private static native void free(long var0);

   public ZstdCompressCtx() {
      this.nativePtr = init();
      if (0L == this.nativePtr) {
         throw new IllegalStateException("ZSTD_createCompressCtx failed");
      }

      this.storeFence();
   }

   @Override
   void doClose() {
      if (this.nativePtr != 0L) {
         free(this.nativePtr);
         this.nativePtr = 0L;
         if (this.seqprod != null) {
            this.seqprod.freeState(this.seqprod_state);
            this.seqprod = null;
         }
      }

      if (this.compression_dict != null) {
         this.compression_dict.releaseSharedLock();
         this.compression_dict = null;
      }
   }

   private void ensureOpen() {
      if (this.nativePtr == 0L) {
         throw new IllegalStateException("Compression context is closed");
      }
   }

   @NotNull
   public ZstdCompressCtx setLevel(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      setLevel0(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   private static native void setLevel0(long var0, int var2);

   @NotNull
   public ZstdCompressCtx setMagicless(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      Zstd.setCompressionMagicless(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   @NotNull
   public ZstdCompressCtx setChecksum(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      setChecksum0(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   private static native void setChecksum0(long var0, boolean var2);

   @NotNull
   public ZstdCompressCtx setWorkers(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionWorkers(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setOverlapLog(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionOverlapLog(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setJobSize(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionJobSize(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setTargetLength(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionTargetLength(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setMinMatch(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionMinMatch(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setSearchLog(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionSearchLog(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setChainLog(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionChainLog(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setHashLog(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionHashLog(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setWindowLog(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionWindowLog(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setStrategy(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setCompressionStrategy(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setContentSize(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      setContentSize0(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   private static native void setContentSize0(long var0, boolean var2);

   @NotNull
   public ZstdCompressCtx setDictID(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      setDictID0(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   private static native void setDictID0(long var0, boolean var2);

   @NotNull
   public ZstdCompressCtx setLong(int var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      Zstd.setCompressionLong(this.nativePtr, var1);
      this.releaseSharedLock();
      return this;
   }

   @NotNull
   public ZstdCompressCtx registerSequenceProducer(@Nullable SequenceProducer var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         if (this.seqprod != null) {
            this.seqprod.freeState(this.seqprod_state);
            this.seqprod = null;
         }

         if (var1 == null) {
            Zstd.registerSequenceProducer(this.nativePtr, 0L, 0L);
         } else {
            this.seqprod_state = var1.createState();
            Zstd.registerSequenceProducer(this.nativePtr, this.seqprod_state, var1.getFunctionPointer());
            this.seqprod = var1;
         }
      } catch (Exception var6) {
         this.seqprod = null;
         Zstd.registerSequenceProducer(this.nativePtr, 0L, 0L);
         throw var6;
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setSequenceProducerFallback(boolean var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setSequenceProducerFallback(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setSearchForExternalRepcodes(@NotNull Zstd.ParamSwitch var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setSearchForExternalRepcodes(this.nativePtr, var1.getValue());
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setValidateSequences(@NotNull Zstd.ParamSwitch var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setValidateSequences(this.nativePtr, var1.getValue());
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   @NotNull
   public ZstdCompressCtx setEnableLongDistanceMatching(@NotNull Zstd.ParamSwitch var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var2 = Zstd.setEnableLongDistanceMatching(this.nativePtr, var1.getValue());
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   long getNativePtr() {
      return this.nativePtr;
   }

   @NotNull
   public ZstdCompressCtx loadDict(@Nullable ZstdDictCompress var1) {
      this.ensureOpen();
      this.acquireSharedLock();
      if (var1 != null) {
         var1.acquireSharedLock();
      }

      try {
         long var2 = this.loadCDictFast0(this.nativePtr, var1);
         if (Zstd.isError(var2)) {
            throw new ZstdException(var2);
         }

         if (this.compression_dict != null) {
            this.compression_dict.releaseSharedLock();
         }

         this.compression_dict = var1;
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   private native long loadCDictFast0(long var1, @Nullable ZstdDictCompress var3);

   @NotNull
   public ZstdCompressCtx loadDict(byte @Nullable [] var1) {
      return this.loadDict(var1, ZstdDictContentType.AUTO);
   }

   @NotNull
   public ZstdCompressCtx loadDict(byte @Nullable [] var1, @NotNull ZstdDictContentType var2) {
      java.util.Objects.requireNonNull(var2, "type");
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var3 = this.loadCDict0(this.nativePtr, var1, var2.value());
         if (Zstd.isError(var3)) {
            throw new ZstdException(var3);
         }

         if (this.compression_dict != null) {
            this.compression_dict.releaseSharedLock();
            this.compression_dict = null;
         }
      } finally {
         this.releaseSharedLock();
      }

      return this;
   }

   private native long loadCDict0(long var1, byte @Nullable [] var3, int var4);

   @NotNull
   public ZstdFrameProgression getFrameProgression() {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         return getFrameProgression0(this.nativePtr);
      } finally {
         this.releaseSharedLock();
      }
   }

   @NotNull
   private static native ZstdFrameProgression getFrameProgression0(long var0);

   public void reset() {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var1 = reset0(this.nativePtr);
         if (Zstd.isError(var1)) {
            throw new ZstdException(var1);
         }

         if (this.compression_dict != null) {
            this.compression_dict.releaseSharedLock();
            this.compression_dict = null;
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long reset0(long var0);

   public void setPledgedSrcSize(long var1) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var3 = setPledgedSrcSize0(this.nativePtr, var1);
         if (Zstd.isError(var3)) {
            throw new ZstdException(var3);
         }
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long setPledgedSrcSize0(long var0, long var2);

   public boolean compressByteBufferStream(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2, @NotNull EndDirective var3) {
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
         long var4;
         if (var1.isDirect()) {
            if (var2.isDirect()) {
               var4 = compressDirectByteBufferStream0(this.nativePtr, var1, var1.position(), var1.limit(), var2, var2.position(), var2.limit(), var3.value());
            } else {
               var4 = compressByteArrayToDirectByteBufferStream0(
                  this.nativePtr, var1, var1.position(), var1.limit(), var2.array(), var2.arrayOffset(), var2.position(), var2.limit(), var3.value()
               );
            }
         } else if (var2.isDirect()) {
            var4 = compressDirectByteBufferToByteArrayStream0(
               this.nativePtr, var1.array(), var1.arrayOffset(), var1.position(), var1.limit(), var2, var2.position(), var2.limit(), var3.value()
            );
         } else {
            var4 = compressByteArrayStream0(
               this.nativePtr,
               var1.array(),
               var1.arrayOffset(),
               var1.position(),
               var1.limit(),
               var2.array(),
               var2.arrayOffset(),
               var2.position(),
               var2.limit(),
               var3.value()
            );
         }

         return updateStreamPositions(var4, var1, var2);
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long compressByteArrayToDirectByteBufferStream0(
      long var0, @NotNull ByteBuffer var2, int var3, int var4, byte @NotNull [] var5, int var6, int var7, int var8, int var9
   );

   private static native long compressDirectByteBufferToByteArrayStream0(
      long var0, byte @NotNull [] var2, int var3, int var4, int var5, @NotNull ByteBuffer var6, int var7, int var8, int var9
   );

   private static native long compressByteArrayStream0(
      long var0, byte @NotNull [] var2, int var3, int var4, int var5, byte @NotNull [] var6, int var7, int var8, int var9, int var10
   );

   public boolean compressDirectByteBufferStream(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2, @NotNull EndDirective var3) {
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var4 = compressDirectByteBufferStream0(this.nativePtr, var1, var1.position(), var1.limit(), var2, var2.position(), var2.limit(), var3.value());
         return updateStreamPositions(var4, var1, var2);
      } finally {
         this.releaseSharedLock();
      }
   }

   private static native long compressDirectByteBufferStream0(
      long var0, @NotNull ByteBuffer var2, int var3, int var4, @NotNull ByteBuffer var5, int var6, int var7, int var8
   );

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

   public int compressDirectByteBuffer(@NotNull ByteBuffer var1, int var2, int var3, @NotNull ByteBuffer var4, int var5, int var6) {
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
         long var7 = compressDirectByteBuffer0(this.nativePtr, var1, var2, var3, var4, var5, var6);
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

   private static native long compressDirectByteBuffer0(long var0, @NotNull ByteBuffer var2, int var3, int var4, @NotNull ByteBuffer var5, int var6, int var7);

   public int compressByteArray(byte @NotNull [] var1, int var2, int var3, byte @NotNull [] var4, int var5, int var6) {
      Objects.checkFromIndexSize(var5, var6, var4.length);
      Objects.checkFromIndexSize(var2, var3, var1.length);
      this.ensureOpen();
      this.acquireSharedLock();

      try {
         long var7 = compressByteArray0(this.nativePtr, var1, var2, var3, var4, var5, var6);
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

   private static native long compressByteArray0(long var0, byte @NotNull [] var2, int var3, int var4, byte @NotNull [] var5, int var6, int var7);

   public int compress(@NotNull ByteBuffer var1, @NotNull ByteBuffer var2) {
      int var3 = this.compressDirectByteBuffer(var1, var1.position(), var1.limit() - var1.position(), var2, var2.position(), var2.limit() - var2.position());
      ((Buffer)var2).position(var2.limit());
      ((Buffer)var1).position(var1.position() + var3);
      return var3;
   }

   @NotNull
   public ByteBuffer compress(@NotNull ByteBuffer var1) throws ZstdException {
      long var2 = Zstd.compressBound(var1.limit() - var1.position());
      if (var2 > 2147483647L) {
         throw new ZstdException(Zstd.errGeneric(), "Max output size is greater than MAX_INT");
      }

      ByteBuffer var4 = ByteBuffer.allocateDirect((int)var2);
      int var5 = this.compressDirectByteBuffer(var4, 0, (int)var2, var1, var1.position(), var1.limit() - var1.position());
      ((Buffer)var1).position(var1.limit());
      ((Buffer)var4).limit(var5);
      return var4;
   }

   public int compress(byte @NotNull [] var1, byte @NotNull [] var2) {
      return this.compressByteArray(var1, 0, var1.length, var2, 0, var2.length);
   }

   public byte @NotNull [] compress(byte @NotNull [] var1) {
      long var2 = Zstd.compressBound(var1.length);
      if (var2 > 2147483647L) {
         throw new ZstdException(Zstd.errGeneric(), "Max output size is greater than MAX_INT");
      }

      byte[] var4 = new byte[(int)var2];
      int var5 = this.compressByteArray(var4, 0, var4.length, var1, 0, var1.length);
      return Arrays.copyOfRange(var4, 0, var5);
   }

   static {
      Native.load();
   }
}
