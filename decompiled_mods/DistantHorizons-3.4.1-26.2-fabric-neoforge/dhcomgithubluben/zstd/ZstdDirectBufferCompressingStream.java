package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;

public class ZstdDirectBufferCompressingStream implements Closeable, Flushable {
   ZstdDirectBufferCompressingStreamNoFinalizer inner;
   private boolean finalize;

   @NotNull
   protected ByteBuffer flushBuffer(@NotNull ByteBuffer var1) throws IOException {
      return var1;
   }

   public ZstdDirectBufferCompressingStream(@NotNull ByteBuffer var1, int var2) throws IOException {
      this.inner = new ZstdDirectBufferCompressingStreamNoFinalizer(var1, var2) {
         @NotNull
         @Override
         protected ByteBuffer flushBuffer(@NotNull ByteBuffer var1) throws IOException {
            return ZstdDirectBufferCompressingStream.this.flushBuffer(var1);
         }
      };
   }

   public static int recommendedOutputBufferSize() {
      return ZstdDirectBufferCompressingStreamNoFinalizer.recommendedOutputBufferSize();
   }

   @NotNull
   public synchronized ZstdDirectBufferCompressingStream setDict(byte @NotNull [] var1) throws IOException {
      this.inner.setDict(var1);
      return this;
   }

   @NotNull
   public synchronized ZstdDirectBufferCompressingStream setDict(@NotNull ZstdDictCompress var1) throws IOException {
      this.inner.setDict(var1);
      return this;
   }

   public void setFinalize(boolean var1) {
      this.finalize = var1;
   }

   public synchronized void compress(@NotNull ByteBuffer var1) throws IOException {
      this.inner.compress(var1);
   }

   @Override
   public synchronized void flush() throws IOException {
      this.inner.flush();
   }

   @Override
   public synchronized void close() throws IOException {
      this.inner.close();
   }

   @Override
   protected void finalize() throws Throwable {
      if (this.finalize) {
         this.close();
      }
   }

   static {
      Native.load();
   }
}
