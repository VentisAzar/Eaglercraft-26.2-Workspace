package dhcomgithubluben.zstd;

import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;

public interface BufferPool {
   @NotNull
   ByteBuffer get(int var1);

   void release(@NotNull ByteBuffer var1);
}
