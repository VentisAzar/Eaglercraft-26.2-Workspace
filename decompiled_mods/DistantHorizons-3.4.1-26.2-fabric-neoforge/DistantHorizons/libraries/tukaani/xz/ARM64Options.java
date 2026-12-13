package DistantHorizons.libraries.tukaani.xz;

import DistantHorizons.libraries.tukaani.xz.simple.ARM64;
import java.io.InputStream;

public final class ARM64Options extends BCJOptions {
   private static final int ALIGNMENT = 4;

   public ARM64Options() {
      super(4);
   }

   @Override
   public FinishableOutputStream getOutputStream(FinishableOutputStream out, ArrayCache arrayCache) {
      return new SimpleOutputStream(out, new ARM64(true, this.startOffset));
   }

   @Override
   public InputStream getInputStream(InputStream in, ArrayCache arrayCache) {
      return new SimpleInputStream(in, new ARM64(false, this.startOffset));
   }

   @Override
   FilterEncoder getFilterEncoder() {
      return new BCJEncoder(this, 10L);
   }
}
