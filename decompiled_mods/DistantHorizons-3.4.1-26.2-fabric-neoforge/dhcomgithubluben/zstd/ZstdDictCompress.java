package dhcomgithubluben.zstd;

import dhcomgithubluben.zstd.util.Native;
import java.nio.ByteBuffer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZstdDictCompress extends SharedDictBase {
   private long nativePtr = 0L;
   private ByteBuffer sharedDict = null;
   private int level = Zstd.defaultCompressionLevel();

   private native void init(byte @NotNull [] var1, int var2, int var3, int var4, int var5);

   private native void initDirect(@NotNull ByteBuffer var1, int var2, int var3, int var4, int var5, int var6);

   private native void free();

   @Nullable
   public ByteBuffer getByReferenceBuffer() {
      return this.sharedDict;
   }

   public ZstdDictCompress(byte @NotNull [] var1, int var2) {
      this(var1, 0, var1.length, var2);
   }

   public ZstdDictCompress(byte @NotNull [] var1, int var2, @NotNull ZstdDictContentType var3) {
      this(var1, 0, var1.length, var2, var3);
   }

   public ZstdDictCompress(byte @NotNull [] var1, int var2, int var3, int var4) {
      this(var1, var2, var3, var4, ZstdDictContentType.AUTO);
   }

   public ZstdDictCompress(byte @NotNull [] var1, int var2, int var3, int var4, @NotNull ZstdDictContentType var5) {
      java.util.Objects.requireNonNull(var5, "type");
      this.level = var4;
      if (var1.length - var2 < 0) {
         throw new IllegalArgumentException("Dictionary buffer is too short");
      }

      if (var2 >= 0 && var3 >= 0 && var3 <= var1.length - var2) {
         this.init(var1, var2, var3, var4, var5.value());
         if (0L == this.nativePtr) {
            throw new IllegalStateException("ZSTD_createCDict failed");
         }

         this.storeFence();
      } else {
         throw new IllegalArgumentException("Invalid offset/length for dictionary buffer");
      }
   }

   public ZstdDictCompress(@NotNull ByteBuffer var1, int var2) {
      this(var1, var2, false);
   }

   public ZstdDictCompress(@NotNull ByteBuffer var1, int var2, boolean var3) {
      this(var1, var2, var3, ZstdDictContentType.AUTO);
   }

   public ZstdDictCompress(@NotNull ByteBuffer var1, int var2, boolean var3, @NotNull ZstdDictContentType var4) {
      java.util.Objects.requireNonNull(var4, "type");
      this.level = var2;
      int var5 = var1.limit() - var1.position();
      if (!var1.isDirect()) {
         throw new IllegalArgumentException("dict must be a direct buffer");
      }

      if (var5 < 0) {
         throw new IllegalArgumentException("dict cannot be empty.");
      }

      this.initDirect(var1, var1.position(), var5, var2, var3 ? 1 : 0, var4.value());
      if (this.nativePtr == 0L) {
         throw new IllegalStateException("ZSTD_createCDict failed");
      }

      if (var3) {
         this.sharedDict = var1;
      }

      this.storeFence();
   }

   int level() {
      return this.level;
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
