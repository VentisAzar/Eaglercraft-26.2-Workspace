package DistantHorizons.libraries.tukaani.xz;

import DistantHorizons.libraries.tukaani.xz.simple.IA64;
import java.io.InputStream;

public final class IA64Options extends BCJOptions {
   private static final int ALIGNMENT = 16;

   public IA64Options() {
      super(16);
   }

   @Override
   public FinishableOutputStream getOutputStream(FinishableOutputStream out, ArrayCache arrayCache) {
      return new SimpleOutputStream(out, new IA64(true, this.startOffset));
   }

   @Override
   public InputStream getInputStream(InputStream in, ArrayCache arrayCache) {
      return new SimpleInputStream(in, new IA64(false, this.startOffset));
   }

   @Override
   FilterEncoder getFilterEncoder() {
      return new BCJEncoder(this, 6L);
   }
}
