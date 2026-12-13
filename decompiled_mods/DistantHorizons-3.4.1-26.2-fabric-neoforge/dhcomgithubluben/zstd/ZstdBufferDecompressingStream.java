package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;

public class ZstdBufferDecompressingStream implements Closeable {
   private final ZstdBufferDecompressingStreamNoFinalizer inner;
   private boolean finalize = true;

   @NotNull
   protected ByteBuffer refill(@NotNull ByteBuffer var1) {
      return var1;
   }

   public ZstdBufferDecompressingStream(@NotNull ByteBuffer var1) {
      this.inner = new ZstdBufferDecompressingStreamNoFinalizer(var1) {
         @NotNull
         @Override
         protected ByteBuffer refill(@NotNull ByteBuffer var1) {
            return ZstdBufferDecompressingStream.this.refill(var1);
         }
      };
   }

   public void setFinalize(boolean var1) {
      this.finalize = var1;
   }

   public synchronized boolean hasRemaining() {
      return this.inner.hasRemaining();
   }

   public static int recommendedTargetBufferSize() {
      return ZstdBufferDecompressingStreamNoFinalizer.recommendedTargetBufferSize();
   }

   @NotNull
   public synchronized ZstdBufferDecompressingStream setDict(byte @NotNull [] var1) throws IOException {
      this.inner.setDict(var1);
      return this;
   }

   @NotNull
   public synchronized ZstdBufferDecompressingStream setDict(@NotNull ZstdDictDecompress var1) throws IOException {
      this.inner.setDict(var1);
      return this;
   }

   @NotNull
   public ZstdBufferDecompressingStream setLongMax(int var1) throws IOException {
      this.inner.setLongMax(var1);
      return this;
   }

   public synchronized int read(@NotNull ByteBuffer var1) throws IOException {
      return this.inner.read(var1);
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
