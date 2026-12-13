package DistantHorizons.libraries.tukaani.xz;

import DistantHorizons.libraries.tukaani.xz.simple.SPARC;
import java.io.InputStream;

public final class SPARCOptions extends BCJOptions {
   private static final int ALIGNMENT = 4;

   public SPARCOptions() {
      super(4);
   }

   @Override
   public FinishableOutputStream getOutputStream(FinishableOutputStream out, ArrayCache arrayCache) {
      return new SimpleOutputStream(out, new SPARC(true, this.startOffset));
   }

   @Override
   public InputStream getInputStream(InputStream in, ArrayCache arrayCache) {
      return new SimpleInputStream(in, new SPARC(false, this.startOffset));
   }

   @Override
   FilterEncoder getFilterEncoder() {
      return new BCJEncoder(this, 9L);
   }
}
