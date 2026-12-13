package DistantHorizons.libraries.tukaani.xz;

import DistantHorizons.libraries.tukaani.xz.simple.ARM;
import java.io.InputStream;

public final class ARMOptions extends BCJOptions {
   private static final int ALIGNMENT = 4;

   public ARMOptions() {
      super(4);
   }

   @Override
   public FinishableOutputStream getOutputStream(FinishableOutputStream out, ArrayCache arrayCache) {
      return new SimpleOutputStream(out, new ARM(true, this.startOffset));
   }

   @Override
   public InputStream getInputStream(InputStream in, ArrayCache arrayCache) {
      return new SimpleInputStream(in, new ARM(false, this.startOffset));
   }

   @Override
   FilterEncoder getFilterEncoder() {
      return new BCJEncoder(this, 7L);
   }
}
