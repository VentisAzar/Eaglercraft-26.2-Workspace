package DistantHorizons.libraries.tukaani.xz.rangecoder;

import DistantHorizons.libraries.tukaani.xz.CorruptedInputException;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class RangeDecoderFromStream extends RangeDecoder {
   private final DataInputStream inData;

   public RangeDecoderFromStream(InputStream in) throws IOException {
      this.inData = new DataInputStream(in);
      if (this.inData.readUnsignedByte() != 0) {
         throw new CorruptedInputException();
      }

      this.code = this.inData.readInt();
      this.range = -1;
   }

   public boolean isFinished() {
      return this.code == 0;
   }

   @Override
   public void normalize() throws IOException {
      if ((this.range & 0xFF000000) == 0) {
         this.code = this.code << 8 | this.inData.readUnsignedByte();
         this.range <<= 8;
      }
   }
}
