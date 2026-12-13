package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class Zstd {
   @NotNull
   private static final String maxDecompressSizeOverride = "ZstdMaxDecompressSize";
   public static final long MAX_DECOMPRESS_SIZE;

   public static long compress(byte @NotNull [] var0, byte @NotNull [] var1, int var2, boolean var3) {
      ZstdCompressCtx var4 = new ZstdCompressCtx();

      try {
         var4.setLevel(var2);
         var4.setChecksum(var3);
         return var4.compress(var0, var1);
      } finally {
         var4.close();
      }
   }

   public static long compress(byte @NotNull [] var0, byte @NotNull [] var1, int var2) {
      return compress(var0, var1, var2, false);
   }

   public static long compressByteArray(byte @NotNull [] var0, int var1, int var2, byte @NotNull [] var3, int var4, int var5, int var6, boolean var7) {
      ZstdCompressCtx var8 = new ZstdCompressCtx();

      try {
         var8.setLevel(var6);
         var8.setChecksum(var7);
         return var8.compressByteArray(var0, var1, var2, var3, var4, var5);
      } finally {
         var8.close();
      }
   }

   public static long compressByteArray(byte @NotNull [] var0, int var1, int var2, byte @NotNull [] var3, int var4, int var5, int var6) {
      return compressByteArray(var0, var1, var2, var3, var4, var5, var6, false);
   }

   public static long compressDirectByteBuffer(
      @NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, int var6, boolean var7
   ) {
      ZstdCompressCtx var8 = new ZstdCompressCtx();

      try {
         var8.setLevel(var6);
         var8.setChecksum(var7);
         return var8.compressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var8.close();
      }
   }

   public static long compressDirectByteBuffer(@NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, int var6) {
      return compressDirectByteBuffer(var0, var1, var2, var3, var4, var5, var6, false);
   }

   public static native long compressUnsafe(long var0, long var2, long var4, long var6, int var8, boolean var9);

   public static long compressUnsafe(long var0, long var2, long var4, long var6, int var8) {
      return compressUnsafe(var0, var2, var4, var6, var8, false);
   }

   public static long compressUsingDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, int var4, byte @NotNull [] var5, int var6) {
      ZstdCompressCtx var7 = new ZstdCompressCtx();

      try {
         var7.setLevel(var6);
         var7.loadDict(var5);
         return var7.compressByteArray(var0, var1, var0.length - var1, var2, var3, var4);
      } finally {
         var7.close();
      }
   }

   public static long compressUsingDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, byte @NotNull [] var4, int var5) {
      ZstdCompressCtx var6 = new ZstdCompressCtx();

      try {
         var6.setLevel(var5);
         var6.loadDict(var4);
         return var6.compressByteArray(var0, var1, var0.length - var1, var2, var3, var2.length - var3);
      } finally {
         var6.close();
      }
   }

   public static long compressDirectByteBufferUsingDict(
      @NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, byte @NotNull [] var6, int var7
   ) {
      ZstdCompressCtx var8 = new ZstdCompressCtx();

      try {
         var8.setLevel(var7);
         var8.loadDict(var6);
         return var8.compressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var8.close();
      }
   }

   public static long compressFastDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, int var4, @NotNull ZstdDictCompress var5) {
      ZstdCompressCtx var6 = new ZstdCompressCtx();

      try {
         var6.loadDict(var5);
         var6.setLevel(var5.level());
         return var6.compressByteArray(var0, var1, var0.length - var1, var2, var3, var4);
      } finally {
         var6.close();
      }
   }

   public static long compressFastDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, @NotNull ZstdDictCompress var4) {
      ZstdCompressCtx var5 = new ZstdCompressCtx();

      try {
         var5.loadDict(var4);
         var5.setLevel(var4.level());
         return var5.compressByteArray(var0, var1, var0.length - var1, var2, var3, var2.length - var3);
      } finally {
         var5.close();
      }
   }

   public static long compress(byte @NotNull [] var0, byte @NotNull [] var1, @NotNull ZstdDictCompress var2) {
      ZstdCompressCtx var3 = new ZstdCompressCtx();

      try {
         var3.loadDict(var2);
         var3.setLevel(var2.level());
         return var3.compress(var0, var1);
      } finally {
         var3.close();
      }
   }

   public static long compressDirectByteBufferFastDict(
      @NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, @NotNull ZstdDictCompress var6
   ) {
      ZstdCompressCtx var7 = new ZstdCompressCtx();

      try {
         var7.loadDict(var6);
         var7.setLevel(var6.level());
         return var7.compressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var7.close();
      }
   }

   public static long decompress(byte @NotNull [] var0, byte @NotNull [] var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   public static int decompress(byte @NotNull [] var0, @NotNull ByteBuffer var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   public static long decompressByteArray(byte @NotNull [] var0, int var1, int var2, byte @NotNull [] var3, int var4, int var5) {
      ZstdDecompressCtx var6 = new ZstdDecompressCtx();

      try {
         return var6.decompressByteArray(var0, var1, var2, var3, var4, var5);
      } finally {
         var6.close();
      }
   }

   public static long decompressDirectByteBuffer(@NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5) {
      ZstdDecompressCtx var6 = new ZstdDecompressCtx();

      try {
         return var6.decompressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var6.close();
      }
   }

   public static native long decompressUnsafe(long var0, long var2, long var4, long var6);

   public static long decompressUsingDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, int var4, byte @NotNull [] var5) {
      ZstdDecompressCtx var6 = new ZstdDecompressCtx();

      try {
         var6.loadDict(var5);
         return var6.decompressByteArray(var0, var1, var0.length - var1, var2, var3, var4);
      } finally {
         var6.close();
      }
   }

   public static long decompressDirectByteBufferUsingDict(
      @NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, byte @NotNull [] var6
   ) {
      ZstdDecompressCtx var7 = new ZstdDecompressCtx();

      try {
         var7.loadDict(var6);
         return var7.decompressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var7.close();
      }
   }

   public static long decompressFastDict(byte @NotNull [] var0, int var1, byte @NotNull [] var2, int var3, int var4, @NotNull ZstdDictDecompress var5) {
      ZstdDecompressCtx var6 = new ZstdDecompressCtx();

      try {
         var6.loadDict(var5);
         return var6.decompressByteArray(var0, var1, var0.length - var1, var2, var3, var4);
      } finally {
         var6.close();
      }
   }

   public static long decompressDirectByteBufferFastDict(
      @NotNull ByteBuffer var0, int var1, int var2, @NotNull ByteBuffer var3, int var4, int var5, @NotNull ZstdDictDecompress var6
   ) {
      ZstdDecompressCtx var7 = new ZstdDecompressCtx();

      try {
         var7.loadDict(var6);
         return var7.decompressDirectByteBuffer(var0, var1, var2, var3, var4, var5);
      } finally {
         var7.close();
      }
   }

   public static native int loadDictDecompress(long var0, byte @NotNull [] var2, int var3);

   public static native int loadFastDictDecompress(long var0, @NotNull ZstdDictDecompress var2);

   public static native int loadDictCompress(long var0, byte @NotNull [] var2, int var3);

   public static native int loadFastDictCompress(long var0, @NotNull ZstdDictCompress var2);

   public static native void registerSequenceProducer(long var0, long var2, long var4);

   public static native int setCompressionChecksums(long var0, boolean var2);

   public static native int setCompressionMagicless(long var0, boolean var2);

   public static native int setCompressionLevel(long var0, int var2);

   public static native int setCompressionLong(long var0, int var2);

   public static native int setCompressionWorkers(long var0, int var2);

   public static native int setCompressionOverlapLog(long var0, int var2);

   public static native int setCompressionJobSize(long var0, int var2);

   public static native int setCompressionTargetLength(long var0, int var2);

   public static native int setCompressionMinMatch(long var0, int var2);

   public static native int setCompressionSearchLog(long var0, int var2);

   public static native int setCompressionChainLog(long var0, int var2);

   public static native int setCompressionHashLog(long var0, int var2);

   public static native int setCompressionWindowLog(long var0, int var2);

   public static native int setCompressionStrategy(long var0, int var2);

   public static native int setDecompressionLongMax(long var0, int var2);

   public static native int setDecompressionMagicless(long var0, boolean var2);

   public static native int setRefMultipleDDicts(long var0, boolean var2);

   public static native int setValidateSequences(long var0, int var2);

   public static native int setSequenceProducerFallback(long var0, boolean var2);

   public static native int setSearchForExternalRepcodes(long var0, int var2);

   public static native int setEnableLongDistanceMatching(long var0, int var2);

   public static long findFrameCompressedSize(byte @NotNull [] var0, int var1, int var2) {
      if (var1 >= 0 && var1 < var0.length) {
         if (var2 >= 0 && var2 <= var0.length - var1) {
            long var3 = findFrameCompressedSize0(var0, var1, var2);
            if (isError(var3)) {
               throw new ZstdException(var3);
            } else {
               return var3;
            }
         } else {
            throw new ArrayIndexOutOfBoundsException(var1 + var2);
         }
      } else {
         throw new ArrayIndexOutOfBoundsException(var1);
      }
   }

   private static native long findFrameCompressedSize0(byte @NotNull [] var0, int var1, int var2);

   public static long findFrameCompressedSize(byte @NotNull [] var0, int var1) {
      return findFrameCompressedSize(var0, var1, var0.length - var1);
   }

   public static long findFrameCompressedSize(byte @NotNull [] var0) {
      return findFrameCompressedSize(var0, 0);
   }

   public static long findFrameCompressedSize(@NotNull ByteBuffer var0) {
      return findDirectByteBufferFrameCompressedSize(var0, var0.position(), var0.limit() - var0.position());
   }

   public static native long findDirectByteBufferFrameCompressedSize(@NotNull ByteBuffer var0, int var1, int var2);

   public static long getFrameContentSize(byte @NotNull [] var0, int var1, int var2, boolean var3) {
      if (var1 >= 0 && var1 < var0.length) {
         if (var2 >= 0 && var2 <= var0.length - var1) {
            return getFrameContentSize0(var0, var1, var2, var3);
         } else {
            throw new ArrayIndexOutOfBoundsException(var1 + var2);
         }
      } else {
         throw new ArrayIndexOutOfBoundsException(var1);
      }
   }

   private static native long getFrameContentSize0(byte @NotNull [] var0, int var1, int var2, boolean var3);

   @Deprecated
   public static long decompressedSize(byte @NotNull [] var0, int var1, int var2, boolean var3) {
      if (var1 >= 0 && var1 < var0.length) {
         if (var2 >= 0 && var2 <= var0.length - var1) {
            return decompressedSize0(var0, var1, var2, var3);
         } else {
            throw new ArrayIndexOutOfBoundsException(var1 + var2);
         }
      } else {
         throw new ArrayIndexOutOfBoundsException(var1);
      }
   }

   private static native long decompressedSize0(byte @NotNull [] var0, int var1, int var2, boolean var3);

   public static long getFrameContentSize(byte @NotNull [] var0, int var1, int var2) {
      return getFrameContentSize(var0, var1, var2, false);
   }

   @Deprecated
   public static long decompressedSize(byte @NotNull [] var0, int var1, int var2) {
      return decompressedSize(var0, var1, var2, false);
   }

   public static long getFrameContentSize(byte @NotNull [] var0, int var1) {
      return getFrameContentSize(var0, var1, var0.length - var1);
   }

   @Deprecated
   public static long decompressedSize(byte @NotNull [] var0, int var1) {
      return decompressedSize(var0, var1, var0.length - var1);
   }

   public static long getFrameContentSize(byte @NotNull [] var0) {
      return getFrameContentSize(var0, 0);
   }

   @Deprecated
   public static long decompressedSize(byte @NotNull [] var0) {
      return decompressedSize(var0, 0);
   }

   @Deprecated
   public static native long decompressedDirectByteBufferSize(@NotNull ByteBuffer var0, int var1, int var2, boolean var3);

   public static native long getDirectByteBufferFrameContentSize(@NotNull ByteBuffer var0, int var1, int var2, boolean var3);

   @Deprecated
   public static long decompressedDirectByteBufferSize(@NotNull ByteBuffer var0, int var1, int var2) {
      return decompressedDirectByteBufferSize(var0, var1, var2, false);
   }

   public static long getDirectByteBufferFrameContentSize(@NotNull ByteBuffer var0, int var1, int var2) {
      return getDirectByteBufferFrameContentSize(var0, var1, var2, false);
   }

   public static native long compressBound(long var0);

   public static native boolean isError(long var0);

   @NotNull
   public static native String getErrorName(long var0);

   public static native long getErrorCode(long var0);

   public static native long errNoError();

   public static native long errGeneric();

   public static native long errPrefixUnknown();

   public static native long errVersionUnsupported();

   public static native long errFrameParameterUnsupported();

   public static native long errFrameParameterWindowTooLarge();

   public static native long errCorruptionDetected();

   public static native long errChecksumWrong();

   public static native long errDictionaryCorrupted();

   public static native long errDictionaryWrong();

   public static native long errDictionaryCreationFailed();

   public static native long errParameterUnsupported();

   public static native long errParameterOutOfBound();

   public static native long errTableLogTooLarge();

   public static native long errMaxSymbolValueTooLarge();

   public static native long errMaxSymbolValueTooSmall();

   public static native long errStageWrong();

   public static native long errInitMissing();

   public static native long errMemoryAllocation();

   public static native long errWorkSpaceTooSmall();

   public static native long errDstSizeTooSmall();

   public static native long errSrcSizeWrong();

   public static native long errDstBufferNull();

   @Deprecated
   public static long trainFromBuffer(byte @NotNull [][] var0, byte @NotNull [] var1, boolean var2, int var3) {
      return trainFromBuffer(var0, var1, var2);
   }

   public static long trainFromBuffer(byte @NotNull [][] var0, byte @NotNull [] var1, boolean var2) {
      java.util.Objects.requireNonNull(var0, "samples");
      java.util.Objects.requireNonNull(var1, "dictBuffer");

      for (byte[] var6 : var0) {
         java.util.Objects.requireNonNull(var6, "sample");
      }

      if (var0.length <= 10) {
         throw new ZstdException(errGeneric(), "nb of samples too low");
      }

      if (!var2) {
         int var7 = (int)(var0.length * 0.75);
         long var8 = 0L;

         for (int var9 = 0; var9 < var7; var9++) {
            var8 += var0[var9].length;
         }

         if (var8 < 8L) {
            throw new ZstdException(errGeneric(), "training samples too small");
         }
      }

      return trainFromBuffer0(var0, var1, var2);
   }

   private static native long trainFromBuffer0(byte @NotNull [][] var0, byte @NotNull [] var1, boolean var2);

   @Deprecated
   public static long trainFromBufferDirect(@NotNull ByteBuffer var0, int @NotNull [] var1, @NotNull ByteBuffer var2, boolean var3, int var4) {
      return trainFromBufferDirect(var0, var1, var2, var3);
   }

   public static long trainFromBufferDirect(@NotNull ByteBuffer var0, int @NotNull [] var1, @NotNull ByteBuffer var2, boolean var3) {
      java.util.Objects.requireNonNull(var0, "samples");
      java.util.Objects.requireNonNull(var1, "sampleSizes");
      java.util.Objects.requireNonNull(var2, "dictBuffer");
      if (var1.length <= 10) {
         throw new ZstdException(errGeneric(), "nb of samples too low");
      }

      if (!var3) {
         int var4 = (int)(var1.length * 0.75);
         long var5 = 0L;

         for (int var7 = 0; var7 < var4; var7++) {
            var5 += var1[var7];
         }

         if (var5 < 8L) {
            throw new ZstdException(errGeneric(), "training samples too small");
         }
      }

      return trainFromBufferDirect0(var0, var1, var2, var3);
   }

   private static native long trainFromBufferDirect0(@NotNull ByteBuffer var0, int @NotNull [] var1, @NotNull ByteBuffer var2, boolean var3);

   public static native long getDictIdFromFrame(byte @NotNull [] var0);

   public static native long getDictIdFromFrameBuffer(@NotNull ByteBuffer var0);

   public static native long getDictIdFromDict(byte @NotNull [] var0);

   private static native long getDictIdFromDictDirect(@NotNull ByteBuffer var0, int var1, int var2);

   public static long getDictIdFromDictDirect(@NotNull ByteBuffer var0) {
      int var1 = var0.limit() - var0.position();
      if (!var0.isDirect()) {
         throw new IllegalArgumentException("dict must be a direct buffer");
      } else if (var1 < 0) {
         throw new IllegalArgumentException("dict cannot be empty.");
      } else {
         return getDictIdFromDictDirect(var0, var0.position(), var1);
      }
   }

   public static long trainFromBuffer(byte @NotNull [][] var0, byte @NotNull [] var1) {
      return trainFromBuffer(var0, var1, false);
   }

   public static long trainFromBufferDirect(@NotNull ByteBuffer var0, int @NotNull [] var1, @NotNull ByteBuffer var2) {
      return trainFromBufferDirect(var0, var1, var2, false);
   }

   public static native int magicNumber();

   public static native int windowLogMin();

   public static native int windowLogMax();

   public static native int chainLogMin();

   public static native int chainLogMax();

   public static native int hashLogMin();

   public static native int hashLogMax();

   public static native int searchLogMin();

   public static native int searchLogMax();

   public static native int searchLengthMin();

   public static native int searchLengthMax();

   public static native int blockSizeMax();

   public static native int defaultCompressionLevel();

   public static native int minCompressionLevel();

   public static native int maxCompressionLevel();

   public static byte @NotNull [] compress(byte @NotNull [] var0) {
      return compress(var0, defaultCompressionLevel());
   }

   public static byte @NotNull [] compress(byte @NotNull [] var0, int var1) {
      ZstdCompressCtx var2 = new ZstdCompressCtx();

      try {
         var2.setLevel(var1);
         return var2.compress(var0);
      } finally {
         var2.close();
      }
   }

   public static int compress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1) {
      return compress(var0, var1, defaultCompressionLevel());
   }

   public static int compress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, int var2, boolean var3) {
      ZstdCompressCtx var4 = new ZstdCompressCtx();

      try {
         var4.setLevel(var2);
         var4.setChecksum(var3);
         return var4.compress(var0, var1);
      } finally {
         var4.close();
      }
   }

   public static int compress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, int var2) {
      return compress(var0, var1, var2, false);
   }

   @NotNull
   public static ByteBuffer compress(@NotNull ByteBuffer var0, int var1) {
      ZstdCompressCtx var2 = new ZstdCompressCtx();

      try {
         var2.setLevel(var1);
         return var2.compress(var0);
      } finally {
         var2.close();
      }
   }

   public static byte @NotNull [] compress(byte @NotNull [] var0, @NotNull ZstdDictCompress var1) {
      ZstdCompressCtx var2 = new ZstdCompressCtx();

      try {
         var2.loadDict(var1);
         var2.setLevel(var1.level());
         return var2.compress(var0);
      } finally {
         var2.close();
      }
   }

   @Deprecated
   public static long compressUsingDict(byte @NotNull [] var0, byte @NotNull [] var1, byte @NotNull [] var2, int var3) {
      return compressUsingDict(var0, 0, var1, 0, var1.length, var2, var3);
   }

   public static byte @NotNull [] compressUsingDict(byte @NotNull [] var0, byte @NotNull [] var1, int var2) {
      ZstdCompressCtx var3 = new ZstdCompressCtx();

      try {
         var3.loadDict(var1);
         var3.setLevel(var2);
         return var3.compress(var0);
      } finally {
         var3.close();
      }
   }

   public static long compress(byte @NotNull [] var0, byte @NotNull [] var1, byte @NotNull [] var2, int var3) {
      return compressUsingDict(var0, 0, var1, 0, var1.length, var2, var3);
   }

   public static int compress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, byte @NotNull [] var2, int var3) {
      ZstdCompressCtx var4 = new ZstdCompressCtx();

      try {
         var4.loadDict(var2);
         var4.setLevel(var3);
         return var4.compress(var0, var1);
      } finally {
         var4.close();
      }
   }

   @NotNull
   public static ByteBuffer compress(@NotNull ByteBuffer var0, byte @NotNull [] var1, int var2) {
      ZstdCompressCtx var3 = new ZstdCompressCtx();

      try {
         var3.loadDict(var1);
         var3.setLevel(var2);
         return var3.compress(var0);
      } finally {
         var3.close();
      }
   }

   public static int compress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, @NotNull ZstdDictCompress var2) {
      ZstdCompressCtx var3 = new ZstdCompressCtx();

      try {
         var3.loadDict(var2);
         var3.setLevel(var2.level());
         return var3.compress(var0, var1);
      } finally {
         var3.close();
      }
   }

   @NotNull
   public static ByteBuffer compress(@NotNull ByteBuffer var0, @NotNull ZstdDictCompress var1) {
      ZstdCompressCtx var2 = new ZstdCompressCtx();

      try {
         var2.loadDict(var1);
         var2.setLevel(var1.level());
         return var2.compress(var0);
      } finally {
         var2.close();
      }
   }

   public static byte @NotNull [] decompress(byte @NotNull [] var0, int var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   public static byte @NotNull [] decompress(byte @NotNull [] var0) {
      ArrayList var1 = new ArrayList();
      int var2 = calculateContentSizeAndFrames(var0, var1);
      byte[] var3 = new byte[var2];
      int var4 = 0;
      int var5 = 0;

      for (int var6 = 0; var6 < var1.size(); var6++) {
         Zstd.FrameData var7 = (Zstd.FrameData)var1.get(var6);
         long var8 = decompressByteArray(var3, var5, (int)var7.contentSize, var0, var4, (int)var7.compressedSize);
         if (isError(var8)) {
            throw new ZstdException(var8, String.format("error %s while decompressing %d frame", getErrorName(var8), var6));
         }

         if (var8 != var7.contentSize) {
            throw new IllegalStateException("decompressed size mismatch");
         }

         var4 += (int)var7.compressedSize;
         var5 += (int)var7.contentSize;
      }

      return var3;
   }

   private static int calculateContentSizeAndFrames(byte @NotNull [] var0, @NotNull List<Zstd.FrameData> var1) {
      long var2 = 0L;
      int var4 = 0;

      while (var4 < var0.length) {
         Zstd.FrameData var5 = new Zstd.FrameData(var0, var4);
         var1.add(var5);
         if (var5.compressedSize > var0.length - var4) {
            throw new RuntimeException("Invalid compressed size");
         }

         if (var5.contentSize < 0L) {
            throw new RuntimeException("Frame content size is invalid");
         }

         if (var5.contentSize > MAX_DECOMPRESS_SIZE) {
            throw new RuntimeException("Frame content size is too large");
         }

         var4 += (int)var5.compressedSize;
         var2 += var5.contentSize;
         if (var2 > MAX_DECOMPRESS_SIZE) {
            throw new RuntimeException("Content size too large");
         }
      }

      return (int)var2;
   }

   public static byte @NotNull [] decompressFrame(byte @NotNull [] var0, int var1, int var2, int var3) {
      ZstdDecompressCtx var4 = new ZstdDecompressCtx();

      try {
         return var4.decompress(var0, var1, var2, var3);
      } finally {
         var4.close();
      }
   }

   public static byte @NotNull [] decompressFrame(byte @NotNull [] var0, int var1) {
      int var2 = (int)findFrameCompressedSize(var0, var1);
      long var3 = getFrameContentSize(var0, var1, var2);
      if (isError(var3)) {
         if (var3 == -1L) {
            throw new ZstdException(var3, "Content size is unknown");
         } else {
            throw new ZstdException(var3);
         }
      } else if (var3 < 0L) {
         throw new RuntimeException("Frame content size is invalid");
      } else if (var3 > MAX_DECOMPRESS_SIZE) {
         throw new RuntimeException("Frame content size is too large");
      } else {
         return decompressFrame(var0, var1, var2, (int)var3);
      }
   }

   public static byte @NotNull [] decompressFrame(byte @NotNull [] var0) {
      return decompressFrame(var0, 0);
   }

   public static int decompress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   public static int decompress(@NotNull ByteBuffer var0, byte @NotNull [] var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   @NotNull
   public static ByteBuffer decompress(@NotNull ByteBuffer var0, int var1) {
      ZstdDecompressCtx var2 = new ZstdDecompressCtx();

      try {
         return var2.decompress(var0, var1);
      } finally {
         var2.close();
      }
   }

   public static byte @NotNull [] decompress(byte @NotNull [] var0, @NotNull ZstdDictDecompress var1, int var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var1);
         return var3.decompress(var0, var2);
      } finally {
         var3.close();
      }
   }

   @Deprecated
   public static long decompressUsingDict(byte @NotNull [] var0, byte @NotNull [] var1, byte @NotNull [] var2) {
      return decompressUsingDict(var0, 0, var1, 0, var1.length, var2);
   }

   public static long decompress(byte @NotNull [] var0, byte @NotNull [] var1, byte @NotNull [] var2) {
      return decompressUsingDict(var0, 0, var1, 0, var1.length, var2);
   }

   public static byte @NotNull [] decompress(byte @NotNull [] var0, byte @NotNull [] var1, int var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var1);
         return var3.decompress(var0, var2);
      } finally {
         var3.close();
      }
   }

   @Deprecated
   public static long decompressedSize(@NotNull ByteBuffer var0) {
      return decompressedDirectByteBufferSize(var0, var0.position(), var0.limit() - var0.position());
   }

   public static long getFrameContentSize(@NotNull ByteBuffer var0) {
      return getDirectByteBufferFrameContentSize(var0, var0.position(), var0.limit() - var0.position());
   }

   public static int decompress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, byte @NotNull [] var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var2);
         return var3.decompress(var0, var1);
      } finally {
         var3.close();
      }
   }

   @NotNull
   public static ByteBuffer decompress(@NotNull ByteBuffer var0, byte @NotNull [] var1, int var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var1);
         return var3.decompress(var0, var2);
      } finally {
         var3.close();
      }
   }

   public static int decompress(@NotNull ByteBuffer var0, @NotNull ByteBuffer var1, @NotNull ZstdDictDecompress var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var2);
         return var3.decompress(var0, var1);
      } finally {
         var3.close();
      }
   }

   @NotNull
   public static ByteBuffer decompress(@NotNull ByteBuffer var0, @NotNull ZstdDictDecompress var1, int var2) {
      ZstdDecompressCtx var3 = new ZstdDecompressCtx();

      try {
         var3.loadDict(var1);
         return var3.decompress(var0, var2);
      } finally {
         var3.close();
      }
   }

   @NotNull
   static ByteBuffer getArrayBackedBuffer(@NotNull BufferPool var0, int var1) throws ZstdIOException {
      ByteBuffer var2 = var0.get(var1);
      if (var2 == null) {
         throw new ZstdIOException(errMemoryAllocation(), "Cannot get ByteBuffer of size " + var1 + " from the BufferPool");
      }

      if (var2.hasArray() && var2.arrayOffset() == 0) {
         return var2;
      }

      var0.release(var2);
      throw new IllegalArgumentException("provided ByteBuffer lacks array or has non-zero arrayOffset");
   }

   static {
      Native.load();

      long var0;
      try {
         String var2 = System.getProperty("ZstdMaxDecompressSize");
         var0 = var2 != null ? Long.parseLong(var2) : 536870912L;
      } catch (NumberFormatException var3) {
         var0 = 536870912L;
      }

      MAX_DECOMPRESS_SIZE = var0;
   }

   private static class FrameData {
      final long contentSize;
      final long compressedSize;

      FrameData(byte @NotNull [] var1, int var2) {
         this.compressedSize = Zstd.findFrameCompressedSize(var1, var2);
         this.contentSize = Zstd.getFrameContentSize(var1, var2, (int)this.compressedSize);
         if (Zstd.isError(this.contentSize)) {
            if (this.contentSize == -1L) {
               throw new ZstdException(this.contentSize, "Content size is unknown");
            } else {
               throw new ZstdException(this.contentSize);
            }
         }
      }
   }

   public enum ParamSwitch {
      AUTO(0),
      ENABLE(1),
      DISABLE(2);

      private int val;

      ParamSwitch(int nullxx) {
         this.val = nullxx;
      }

      public int getValue() {
         return this.val;
      }
   }
}
