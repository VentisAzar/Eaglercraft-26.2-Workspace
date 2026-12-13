package dhcomgithubluben.zstd;

import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;

public class NoPool implements BufferPool {
   @NotNull
   public static final BufferPool INSTANCE = new NoPool();

   private NoPool() {
   }

   @NotNull
   @Override
   public ByteBuffer get(int var1) {
      return ByteBuffer.allocate(var1);
   }

   @Override
   public void release(@NotNull ByteBuffer var1) {
   }
}
