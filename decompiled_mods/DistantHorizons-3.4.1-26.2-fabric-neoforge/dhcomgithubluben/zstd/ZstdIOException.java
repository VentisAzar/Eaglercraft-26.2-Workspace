package dhcomgithubluben.zstd;

import java.io.IOException;
import org.jetbrains.annotations.NotNull;

public class ZstdIOException extends IOException {
   private long code;

   public ZstdIOException(long var1) {
      this(Zstd.getErrorCode(var1), Zstd.getErrorName(var1));
   }

   public ZstdIOException(long var1, @NotNull String var3) {
      super(var3);
      this.code = var1;
   }

   public long getErrorCode() {
      return this.code;
   }
}
