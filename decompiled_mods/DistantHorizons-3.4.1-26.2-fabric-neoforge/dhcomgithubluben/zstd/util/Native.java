package dhcomgithubluben.zstd.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum Native {
   @NotNull
   private static final String nativePathOverride = "ZstdNativePath";
   @NotNull
   private static final String tempFolderOverride = "ZstdTempFolder";
   @NotNull
   private static final String libnameShort = "zstd-jni_dh-1.6.0-1";
   @NotNull
   private static final String libname = "libzstd-jni_dh-1.6.0-1";
   @NotNull
   private static final String errorMsg = "Unsupported OS/arch, cannot find "
      + resourceName()
      + " or load "
      + "zstd-jni_dh-1.6.0-1"
      + " from system libraries. Please try building from source the jar or providing "
      + "libzstd-jni_dh-1.6.0-1"
      + " in your system.";
   @NotNull
   private static AtomicBoolean loaded = new AtomicBoolean(false);

   @NotNull
   private static String osName() {
      String var0 = System.getProperty("os.name");
      String var1 = (var0 == null ? "" : var0).toLowerCase().replace(' ', '_');
      if (var1.startsWith("win")) {
         return "win";
      } else {
         return var1.startsWith("mac") ? "darwin" : var1;
      }
   }

   @NotNull
   private static String libExtension() {
      if (osName().contains("os_x") || osName().contains("darwin")) {
         return "dylib";
      } else {
         return osName().contains("win") ? "dll" : "so";
      }
   }

   @NotNull
   private static String resourceName() {
      String var0 = osName();
      String var1 = System.getProperty("os.arch");
      if (var0.equals("darwin") && "amd64".equals(var1)) {
         var1 = "x86_64";
      }

      return "/" + var0 + "/" + var1 + "/" + "libzstd-jni_dh-1.6.0-1" + "." + libExtension();
   }

   public static synchronized void assumeLoaded() {
      loaded.set(true);
   }

   public static synchronized boolean isLoaded() {
      return loaded.get();
   }

   private static void loadLibrary(@NotNull final String var0) {
      AccessController.doPrivileged(new PrivilegedAction<Void>() {
         @Nullable
         public Void run() {
            System.loadLibrary(var0);
            return null;
         }
      });
   }

   private static void loadLibraryFile(@NotNull final String var0) {
      AccessController.doPrivileged(new PrivilegedAction<Void>() {
         @Nullable
         public Void run() {
            System.load(var0);
            return null;
         }
      });
   }

   public static synchronized void load() {
      String var0 = System.getProperty("ZstdTempFolder");
      if (var0 == null) {
         load(null);
      } else {
         load(new File(var0));
      }
   }

   public static synchronized void load(@Nullable File var0) {
      if (!loaded.get()) {
         String var1 = resourceName();
         String var2 = System.getProperty("ZstdNativePath");
         if (var2 != null) {
            loadLibraryFile(var2);
            loaded.set(true);
         } else {
            try {
               loadLibrary("zstd-jni_dh-1.6.0-1");
               loaded.set(true);
            } catch (Throwable var23) {
               InputStream var3 = Native.class.getResourceAsStream(var1);
               if (var3 == null) {
                  UnsatisfiedLinkError var24 = new UnsatisfiedLinkError("Failed to open resource " + var1 + " as stream:\n" + errorMsg);
                  throw var24;
               }

               File var4 = null;
               FileOutputStream var5 = null;

               try {
                  var4 = File.createTempFile("libzstd-jni_dh-1.6.0-1", "." + libExtension(), var0);
                  var4.deleteOnExit();
                  var5 = new FileOutputStream(var4);
                  byte[] var6 = new byte[4096];

                  while (true) {
                     int var25 = var3.read(var6);
                     if (var25 == -1) {
                        try {
                           var5.flush();
                           var5.close();
                           var5 = null;
                        } catch (IOException var20) {
                        }

                        try {
                           loadLibraryFile(var4.getAbsolutePath());
                        } catch (UnsatisfiedLinkError var19) {
                           UnsatisfiedLinkError var8 = new UnsatisfiedLinkError(var19.getMessage() + "\n" + errorMsg);
                           var8.setStackTrace(var19.getStackTrace());
                           throw var8;
                        }

                        loaded.set(true);
                        return;
                     }

                     var5.write(var6, 0, var25);
                  }
               } catch (IOException var21) {
                  ExceptionInInitializerError var7 = new ExceptionInInitializerError("Cannot unpack libzstd-jni-1.6.0-1: " + var21.getMessage());
                  var7.setStackTrace(var21.getStackTrace());
                  throw var7;
               } finally {
                  try {
                     var3.close();
                     if (var5 != null) {
                        var5.close();
                     }

                     if (var4 != null && var4.exists()) {
                        var4.delete();
                     }
                  } catch (IOException var18) {
                  }
               }
            }
         }
      }
   }
}
