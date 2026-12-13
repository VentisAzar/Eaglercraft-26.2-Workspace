package DistantHorizons.libraries.tukaani.xz;

import DistantHorizons.libraries.tukaani.xz.simple.RISCVDecoder;
import DistantHorizons.libraries.tukaani.xz.simple.RISCVEncoder;
import java.io.InputStream;

public final class RISCVOptions extends BCJOptions {
   private static final int ALIGNMENT = 2;

   public RISCVOptions() {
      super(2);
   }

   @Override
   public FinishableOutputStream getOutputStream(FinishableOutputStream out, ArrayCache arrayCache) {
      return new SimpleOutputStream(out, new RISCVEncoder(this.startOffset));
   }

   @Override
   public InputStream getInputStream(InputStream in, ArrayCache arrayCache) {
      return new SimpleInputStream(in, new RISCVDecoder(this.startOffset));
   }

   @Override
   FilterEncoder getFilterEncoder() {
      return new BCJEncoder(this, 11L);
   }
}
