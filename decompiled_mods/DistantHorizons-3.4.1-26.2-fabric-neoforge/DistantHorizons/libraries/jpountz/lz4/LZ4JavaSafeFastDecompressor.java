package DistantHorizons.libraries.jpountz.lz4;

import DistantHorizons.libraries.jpountz.util.ByteBufferUtils;
import DistantHorizons.libraries.jpountz.util.SafeUtils;
import java.nio.ByteBuffer;

final class LZ4JavaSafeFastDecompressor extends LZ4FastDecompressor {
   public static final LZ4FastDecompressor INSTANCE = new LZ4JavaSafeFastDecompressor();

   @Override
   public int decompress(byte[] src, int srcOff, byte[] dest, int destOff, int destLen) {
      SafeUtils.checkRange(src, srcOff);
      SafeUtils.checkRange(dest, destOff, destLen);
      if (destLen == 0) {
         if (SafeUtils.readByte(src, srcOff) != 0) {
            throw new LZ4Exception("Malformed input at " + srcOff);
         } else {
            return 1;
         }
      } else {
         int destEnd = destOff + destLen;
         int sOff = srcOff;
         int dOff = destOff;

         while (true) {
            int token = SafeUtils.readByte(src, sOff) & 255;
            sOff++;
            int literalLen = token >>> 4;
            if (literalLen == 15) {
               byte len = -1;

               while ((len = SafeUtils.readByte(src, sOff++)) == -1) {
                  literalLen += 255;
               }

               literalLen += len & 255;
            }

            int literalCopyEnd = dOff + literalLen;
            if (literalCopyEnd > destEnd - 8) {
               if (literalCopyEnd != destEnd) {
                  throw new LZ4Exception("Malformed input at " + sOff);
               }

               LZ4SafeUtils.safeArraycopy(src, sOff, dest, dOff, literalLen);
               sOff += literalLen;
               return sOff - srcOff;
            }

            LZ4SafeUtils.wildArraycopy(src, sOff, dest, dOff, literalLen);
            sOff += literalLen;
            dOff = literalCopyEnd;
            int matchDec = SafeUtils.readShortLE(src, sOff);
            sOff += 2;
            int matchOff = dOff - matchDec;
            if (matchOff < destOff) {
               throw new LZ4Exception("Malformed input at " + sOff);
            }

            int matchLen = token & 15;
            if (matchLen == 15) {
               byte len = -1;

               while ((len = SafeUtils.readByte(src, sOff++)) == -1) {
                  matchLen += 255;
               }

               matchLen += len & 255;
            }

            matchLen += 4;
            int matchCopyEnd = dOff + matchLen;
            if (matchCopyEnd > destEnd - 8) {
               if (matchCopyEnd > destEnd) {
                  throw new LZ4Exception("Malformed input at " + sOff);
               }

               LZ4SafeUtils.safeIncrementalCopy(dest, matchOff, dOff, matchLen);
            } else {
               LZ4SafeUtils.wildIncrementalCopy(dest, matchOff, dOff, matchCopyEnd);
            }

            dOff = matchCopyEnd;
         }
      }
   }

   @Override
   public int decompress(ByteBuffer src, int srcOff, ByteBuffer dest, int destOff, int destLen) {
      if (src.hasArray() && dest.hasArray()) {
         return this.decompress(src.array(), srcOff + src.arrayOffset(), dest.array(), destOff + dest.arrayOffset(), destLen);
      }

      src = ByteBufferUtils.inNativeByteOrder(src);
      dest = ByteBufferUtils.inNativeByteOrder(dest);
      ByteBufferUtils.checkRange(src, srcOff);
      ByteBufferUtils.checkRange(dest, destOff, destLen);
      if (destLen == 0) {
         if (ByteBufferUtils.readByte(src, srcOff) != 0) {
            throw new LZ4Exception("Malformed input at " + srcOff);
         } else {
            return 1;
         }
      } else {
         int destEnd = destOff + destLen;
         int sOff = srcOff;
         int dOff = destOff;

         while (true) {
            int token = ByteBufferUtils.readByte(src, sOff) & 255;
            sOff++;
            int literalLen = token >>> 4;
            if (literalLen == 15) {
               byte len = -1;

               while ((len = ByteBufferUtils.readByte(src, sOff++)) == -1) {
                  literalLen += 255;
               }

               literalLen += len & 255;
            }

            int literalCopyEnd = dOff + literalLen;
            if (literalCopyEnd > destEnd - 8) {
               if (literalCopyEnd != destEnd) {
                  throw new LZ4Exception("Malformed input at " + sOff);
               }

               LZ4ByteBufferUtils.safeArraycopy(src, sOff, dest, dOff, literalLen);
               sOff += literalLen;
               return sOff - srcOff;
            }

            LZ4ByteBufferUtils.wildArraycopy(src, sOff, dest, dOff, literalLen);
            sOff += literalLen;
            dOff = literalCopyEnd;
            int matchDec = ByteBufferUtils.readShortLE(src, sOff);
            sOff += 2;
            int matchOff = dOff - matchDec;
            if (matchOff < destOff) {
               throw new LZ4Exception("Malformed input at " + sOff);
            }

            int matchLen = token & 15;
            if (matchLen == 15) {
               byte len = -1;

               while ((len = ByteBufferUtils.readByte(src, sOff++)) == -1) {
                  matchLen += 255;
               }

               matchLen += len & 255;
            }

            matchLen += 4;
            int matchCopyEnd = dOff + matchLen;
            if (matchCopyEnd > destEnd - 8) {
               if (matchCopyEnd > destEnd) {
                  throw new LZ4Exception("Malformed input at " + sOff);
               }

               LZ4ByteBufferUtils.safeIncrementalCopy(dest, matchOff, dOff, matchLen);
            } else {
               LZ4ByteBufferUtils.wildIncrementalCopy(dest, matchOff, dOff, matchCopyEnd);
            }

            dOff = matchCopyEnd;
         }
      }
   }
}
