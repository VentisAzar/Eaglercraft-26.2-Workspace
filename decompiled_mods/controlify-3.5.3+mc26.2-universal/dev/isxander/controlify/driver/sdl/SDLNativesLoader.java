package dev.isxander.controlify.driver.sdl;

import dev.isxander.controlify.platform.main.PlatformMainUtil;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.Platform;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import dev.isxander.sdl.Sdl;
import dev.isxander.sdl.SdlLoader;
import dev.isxander.sdl.SdlVersion.SdlVersionNumber;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;
import org.apache.commons.io.function.IOSupplier;

public class SDLNativesLoader {
   private static final boolean LWJGL_SDL_AVAILABLE = false;
   private static final boolean NATIVES_IN_JAR = true;
   private static final String NATIVE_SDL_NAME = System.mapLibraryName("SDL3");
   private static final String NATIVE_SDL_PATH = Platform.getResourcePrefix() + "/" + NATIVE_SDL_NAME;
   private static final ControlifyLogger LOGGER = CUtil.LOGGER.createSubLogger("SDLNativesLoader");

   public static Sdl load() {
      ServiceLoader<SdlLoader> serviceLoader = ServiceLoader.load(SdlLoader.class);
      LOGGER.debugLog("Using in-jar SDL path {}", NATIVE_SDL_PATH);
      Sdl sdl = loadFromControlifyNatives(serviceLoader)
         .or(() -> loadFromLwjgl(serviceLoader))
         .or(() -> loadFromNativesInJar(serviceLoader))
         .or(() -> loadFromSystem(serviceLoader))
         .orElseThrow(() -> new IllegalStateException("Could not load SDL natives"));
      startSdl(sdl);
      return sdl;
   }

   private static Optional<Sdl> loadFromControlifyNatives(ServiceLoader<SdlLoader> serviceLoader) {
      SdlLoader sdlLoader = serviceLoader.stream().map(Provider::get).filter(loader -> loader.name().equals("ffm")).findAny().orElse(null);
      if (sdlLoader == null) {
         return Optional.empty();
      }

      Optional<Sdl> sdl = PlatformMainUtil.getModFileInputStream("controlify_natives", NATIVE_SDL_PATH)
         .flatMap(path -> loadFromInputStream(sdlLoader, (IOSupplier<InputStream>)path));
      sdl.ifPresent(var0 -> LOGGER.log("Loaded SDL from controlify_natives"));
      return sdl;
   }

   private static Optional<Sdl> loadFromLwjgl(ServiceLoader<SdlLoader> serviceLoader) {
      return Optional.empty();
   }

   private static Optional<Sdl> loadFromNativesInJar(ServiceLoader<SdlLoader> serviceLoader) {
      SdlLoader sdlLoader = serviceLoader.stream().map(Provider::get).filter(loader -> loader.name().equals("ffm")).findAny().orElse(null);
      if (sdlLoader == null) {
         return Optional.empty();
      }

      Optional<Sdl> sdl = PlatformMainUtil.getModFileInputStream("controlify", NATIVE_SDL_PATH)
         .flatMap(path -> loadFromInputStream(sdlLoader, (IOSupplier<InputStream>)path));
      sdl.ifPresent(var0 -> LOGGER.log("Loaded SDL from controlify"));
      return sdl;
   }

   private static Optional<Sdl> loadFromInputStream(SdlLoader sdlLoader, IOSupplier<InputStream> supplier) {
      Path temporaryFile = null;

      try (InputStream is = (InputStream)supplier.get()) {
         temporaryFile = Files.createTempFile("controlify-native-", NATIVE_SDL_NAME);
         Files.copy(is, temporaryFile, StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException e) {
         LOGGER.error("Failed to copy from input stream -> {}", e, temporaryFile);
         return Optional.empty();
      }

      temporaryFile.toFile().deleteOnExit();

      try {
         return Optional.of(sdlLoader.create(temporaryFile));
      } catch (Exception e) {
         LOGGER.error("Failed to bind SDL from input stream", e);
         return Optional.empty();
      }
   }

   private static Optional<Sdl> loadFromSystem(ServiceLoader<SdlLoader> serviceLoader) {
      SdlLoader sdlLoader = serviceLoader.stream().map(Provider::get).filter(loader -> loader.name().equals("ffm")).findAny().orElse(null);
      if (sdlLoader == null) {
         return Optional.empty();
      }

      try {
         Optional<Sdl> sdl = Optional.ofNullable(sdlLoader.create());
         sdl.ifPresent(var0 -> LOGGER.log("Loaded SDL from system"));
         return sdl;
      } catch (UnsatisfiedLinkError e) {
         LOGGER.warn("System did not provide SDL", e);
         return Optional.empty();
      }
   }

   private static void startSdl(Sdl sdl) {
      SdlVersionNumber nativesVersion = SdlVersionNumber.fromPacked(sdl.version().SDL_GetVersion());
      SdlVersionNumber javaVersion = sdl.version().SDL_GetJavaBindingsVersion();
      LOGGER.log("Loading SDL3 version: {}. Java bindings targeting: {}", nativesVersion, javaVersion);
      if (!nativesVersion.equals(javaVersion)) {
         LOGGER.warn(
            "SDL3 NATIVE LIBRARY VERSION MISMATCH! Java bindings are targeting a different version of SDL3 than the loaded native library. This may cause issues."
         );
      }

      sdl.hints().SDL_SetHint("SDL_JOYSTICK_GAMEINPUT", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_HIDAPI", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_ENHANCED_REPORTS", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_HIDAPI_STEAM", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_ROG_CHAKRAM", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_ALLOW_BACKGROUND_EVENTS", "1");
      sdl.hints().SDL_SetHint("SDL_JOYSTICK_LINUX_DEADZONES", "1");
      if (!sdl.init().SDL_Init(25088)) {
         LOGGER.error("Failed to initialise SDL3: {}", sdl.error().SDL_GetError());
         throw new RuntimeException("Failed to initialise SDL3: " + sdl.error().SDL_GetError());
      }

      if (!sdl.init().SDL_InitSubSystem(16)) {
         LOGGER.warn("Failed to initialise SDL3's audio subsystem, continuing without audio: {}", sdl.error().SDL_GetError());
      }

      LOGGER.log("Successfully initialised SDL subsystems");
   }
}
