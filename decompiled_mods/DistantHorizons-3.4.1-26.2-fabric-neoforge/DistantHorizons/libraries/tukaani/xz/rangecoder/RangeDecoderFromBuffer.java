package DistantHorizons.libraries.tukaani.xz.rangecoder;

import DistantHorizons.libraries.tukaani.xz.ArrayCache;
import DistantHorizons.libraries.tukaani.xz.CorruptedInputException;
import java.io.DataInputStream;
import java.io.IOException;

public final class RangeDecoderFromBuffer extends RangeDecoder {
   private static final int INIT_SIZE = 5;
   private final byte[] buf;
   private int pos;

   public RangeDecoderFromBuffer(int inputSizeMax, ArrayCache arrayCache) {
      this.buf = arrayCache.getByteArray(inputSizeMax - 5, false);
      this.pos = this.buf.length;
   }

   public void putArraysToCache(ArrayCache arrayCache) {
      arrayCache.putArray(this.buf);
   }

   public void prepareInputBuffer(DataInputStream in, int len) throws IOException {
      if (len < 5) {
         throw new CorruptedInputException();
      }

      if (in.readUnsignedByte() != 0) {
         throw new CorruptedInputException();
      }

      this.code = in.readInt();
      this.range = -1;
      len -= 5;
      this.pos = this.buf.length - len;
      in.readFully(this.buf, this.pos, len);
   }

   public boolean isFinished() {
      return this.pos == this.buf.length && this.code == 0;
   }

   @Override
   public void normalize() throws IOException {
      if ((this.range & 0xFF000000) == 0) {
         try {
            this.code = this.code << 8 | this.buf[this.pos++] & 255;
            this.range <<= 8;
         } catch (ArrayIndexOutOfBoundsException e) {
            throw new CorruptedInputException();
         }
      }
   }
}
