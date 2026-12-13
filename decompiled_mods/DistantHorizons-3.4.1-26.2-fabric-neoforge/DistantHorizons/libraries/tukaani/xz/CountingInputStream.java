package DistantHorizons.libraries.tukaani.xz;

import java.io.IOException;
import java.io.InputStream;

class CountingInputStream extends CloseIgnoringInputStream {
   private long size = 0L;

   public CountingInputStream(InputStream in) {
      super(in);
   }

   @Override
   public int read() throws IOException {
      int ret = this.in.read();
      if (ret != -1 && this.size >= 0L) {
         this.size++;
      }

      return ret;
   }

   @Override
   public int read(byte[] b, int off, int len) throws IOException {
      int ret = this.in.read(b, off, len);
      if (ret > 0 && this.size >= 0L) {
         this.size += ret;
      }

      return ret;
   }

   public long getSize() {
      return this.size;
   }
}
