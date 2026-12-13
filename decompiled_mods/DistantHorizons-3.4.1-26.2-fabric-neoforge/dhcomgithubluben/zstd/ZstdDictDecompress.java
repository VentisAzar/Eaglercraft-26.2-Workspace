package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdDictDecompress extends SharedDictBase {
   private long nativePtr = 0L;
   private ByteBuffer sharedDict = null;

   private native void init(byte @NotNull [] var1, int var2, int var3, int var4);

   private native void initDirect(@NotNull ByteBuffer var1, int var2, int var3, int var4, int var5);

   private native void free();

   @Nullable
   public ByteBuffer getByReferenceBuffer() {
      return this.sharedDict;
   }

   public ZstdDictDecompress(byte @NotNull [] var1) {
      this(var1, 0, var1.length);
   }

   public ZstdDictDecompress(byte @NotNull [] var1, @NotNull ZstdDictContentType var2) {
      this(var1, 0, var1.length, var2);
   }

   public ZstdDictDecompress(byte @NotNull [] var1, int var2, int var3) {
      this(var1, var2, var3, ZstdDictContentType.AUTO);
   }

   public ZstdDictDecompress(byte @NotNull [] var1, int var2, int var3, @NotNull ZstdDictContentType var4) {
      java.util.Objects.requireNonNull(var4, "type");
      if (var2 >= 0 && var3 >= 0 && var3 <= var1.length - var2) {
         this.init(var1, var2, var3, var4.value());
         if (this.nativePtr == 0L) {
            throw new IllegalStateException("ZSTD_createDDict failed");
         }

         this.storeFence();
      } else {
         throw new IllegalArgumentException("Invalid offset/length for dictionary buffer");
      }
   }

   public ZstdDictDecompress(@NotNull ByteBuffer var1) {
      this(var1, false);
   }

   public ZstdDictDecompress(@NotNull ByteBuffer var1, boolean var2) {
      this(var1, var2, ZstdDictContentType.AUTO);
   }

   public ZstdDictDecompress(@NotNull ByteBuffer var1, boolean var2, @NotNull ZstdDictContentType var3) {
      java.util.Objects.requireNonNull(var3, "type");
      int var4 = var1.limit() - var1.position();
      if (!var1.isDirect()) {
         throw new IllegalArgumentException("dict must be a direct buffer");
      }

      if (var4 < 0) {
         throw new IllegalArgumentException("dict cannot be empty.");
      }

      this.initDirect(var1, var1.position(), var4, var2 ? 1 : 0, var3.value());
      if (this.nativePtr == 0L) {
         throw new IllegalStateException("ZSTD_createDDict failed");
      }

      if (var2) {
         this.sharedDict = var1;
      }

      this.storeFence();
   }

   long nativePtr() {
      return this.nativePtr;
   }

   @Override
   void doClose() {
      if (this.nativePtr != 0L) {
         this.free();
         this.nativePtr = 0L;
         this.sharedDict = null;
      }
   }

   static {
      Native.load();
   }
}
