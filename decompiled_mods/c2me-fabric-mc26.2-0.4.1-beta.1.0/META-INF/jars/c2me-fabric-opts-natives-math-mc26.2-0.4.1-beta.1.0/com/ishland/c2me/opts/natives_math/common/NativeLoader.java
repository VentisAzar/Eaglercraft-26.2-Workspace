package com.ishland.c2me.opts.natives_math.common;

import com.ishland.c2me.opts.natives_math.ModuleEntryPoint;
import io.netty.util.internal.SystemPropertyUtil;
import java.io.InputStream;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NativeLoader {
   private static final Logger LOGGER = LoggerFactory.getLogger(NativeLoader.class);
   public static final String NORMALIZED_ARCH = normalizeArch(SystemPropertyUtil.get("os.arch", ""));
   public static final String NORMALIZED_OS = normalizeOs(SystemPropertyUtil.get("os.name", ""));
   private static final Arena arena = Arena.ofAuto();
   public static final SymbolLookup lookup;
   public static final Linker linker = Linker.nativeLinker();
   public static final ISATarget currentMachineTarget;

   public static String getAvailabilityString() {
      return lookup != null ? String.format("Available, with ISA target %s", currentMachineTarget) : "Unavailable";
   }

   private static SymbolLookup load0(String libName) {
      try (InputStream in = NativeLoader.class.getClassLoader().getResourceAsStream(libName)) {
         if (in == null) {
            LOGGER.warn("Cannot find native library {}, possibly unsupported platform for native acceleration", libName);
            return null;
         }

         Path tempFile;
         if (Boolean.getBoolean("vectorizedgen.preserveNative")) {
            tempFile = Path.of(".", libName);
         } else {
            tempFile = Files.createTempFile(null, libName);
            tempFile.toFile().deleteOnExit();
         }

         Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
         return SymbolLookup.libraryLookup(tempFile, arena);
      } catch (Throwable e) {
         LOGGER.warn("Failed to load native library", e);
         return null;
      }
   }

   private static String normalize(String value) {
      return value.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "");
   }

   private static String normalizeArch(String value) {
      value = normalize(value);
      if (value.matches("^(x8664|amd64|ia32e|em64t|x64)$")) {
         return "x86_64";
      } else if (value.matches("^(x8632|x86|i[3-6]86|ia32|x32)$")) {
         return "x86_32";
      } else if (value.matches("^(ia64|itanium64)$")) {
         return "itanium_64";
      } else if (value.matches("^(sparc|sparc32)$")) {
         return "sparc_32";
      } else if (value.matches("^(sparcv9|sparc64)$")) {
         return "sparc_64";
      } else if (value.matches("^(arm|arm32)$")) {
         return "arm_32";
      } else if ("aarch64".equals(value)) {
         return "aarch_64";
      } else if (value.matches("^(ppc|ppc32)$")) {
         return "ppc_32";
      } else if ("ppc64".equals(value)) {
         return "ppc_64";
      } else if ("ppc64le".equals(value)) {
         return "ppcle_64";
      } else if ("s390".equals(value)) {
         return "s390_32";
      } else if ("s390x".equals(value)) {
         return "s390_64";
      } else {
         return "loongarch64".equals(value) ? "loongarch_64" : "unknown";
      }
   }

   private static String normalizeOs(String value) {
      value = normalize(value);
      if (value.startsWith("aix")) {
         return "aix";
      }

      if (value.startsWith("hpux")) {
         return "hpux";
      }

      if (!value.startsWith("os400") || value.length() > 5 && Character.isDigit(value.charAt(5))) {
         if (value.startsWith("linux")) {
            return "linux";
         } else if (value.startsWith("macosx") || value.startsWith("osx") || value.startsWith("darwin")) {
            return "osx";
         } else if (value.startsWith("freebsd")) {
            return "freebsd";
         } else if (value.startsWith("openbsd")) {
            return "openbsd";
         } else if (value.startsWith("netbsd")) {
            return "netbsd";
         } else if (value.startsWith("solaris") || value.startsWith("sunos")) {
            return "sunos";
         } else {
            return value.startsWith("windows") ? "windows" : "unknown";
         }
      } else {
         return "os400";
      }
   }

   static {
      String libName = String.format("%s-%s-%s", NORMALIZED_OS, NORMALIZED_ARCH, System.mapLibraryName("c2me-opts-natives-math"));
      lookup = load0(libName);
      if (lookup == null) {
         currentMachineTarget = null;
      } else {
         try {
            LOGGER.info(
               "Attempting to call native library. If your game crashes right after this point, native acceleration may not be available for your system."
            );
            int level = (int)linker.downcallHandle(
                  lookup.find("c2me_natives_get_system_isa").get(), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_BOOLEAN)
               )
               .invokeExact((boolean)(Boolean.getBoolean("com.ishland.c2me.opts.natives_math.duringGameInit") ? ModuleEntryPoint.allowAVX512 : true));
            ISATarget target = (ISATarget)((Enum[])ISATarget.getInstance().getEnumConstants())[level];

            while (!target.isNativelySupported()) {
               target = (ISATarget)((Enum[])ISATarget.getInstance().getEnumConstants())[target.ordinal() - 1];
            }

            currentMachineTarget = target;
            LOGGER.info("Detected maximum supported ISA target: {}", currentMachineTarget);
         } catch (Throwable e) {
            throw new RuntimeException(e);
         }
      }
   }
}
