package net.raphimc.immediatelyfast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.systems.DeviceInfo;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.raphimc.immediatelyfast.feature.core.ImmediatelyFastConfig;
import net.raphimc.immediatelyfast.feature.core.ImmediatelyFastRuntimeConfig;
import net.raphimc.immediatelyfast.feature.sign_text_buffering.SignTextCache;
import net.raphimc.immediatelyfast.service.PlatformService;
import org.lwjgl.system.MathUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ImmediatelyFast {
   public static final Logger LOGGER = LoggerFactory.getLogger("ImmediatelyFast");
   public static String VERSION;
   public static ImmediatelyFastConfig config;
   public static ImmediatelyFastRuntimeConfig runtimeConfig;
   public static SignTextCache signTextCache;

   public static void earlyInit() {
      if (config == null) {
         loadConfig();
         createRuntimeConfig();
         VERSION = PlatformService.INSTANCE.getModVersion("immediatelyfast").orElseThrow(NullPointerException::new);
         if (!config.debug_only_and_not_recommended_disable_mod_conflict_handling
            && config.experimental_sign_text_buffering
            && PlatformService.INSTANCE.getModVersion("iris").isPresent()) {
            LOGGER.warn("Iris detected. Force disabling sign text buffering optimization.");
            config.experimental_sign_text_buffering = false;
         }
      }
   }

   public static void onRenderSystemInit() {
      DeviceInfo deviceInfo = RenderSystem.getDevice().getDeviceInfo();
      String gpuVendor = deviceInfo.vendorName();
      String gpuModel = deviceInfo.name();
      String backendName = deviceInfo.backendName();
      String backendVersion = deviceInfo.driverInfo();
      LOGGER.info("Initializing ImmediatelyFast " + VERSION + " on " + gpuModel + " (" + gpuVendor + ") with " + backendName + " " + backendVersion);
      String gpuVendorLower = gpuVendor.toLowerCase();
      boolean isNvidia = gpuVendorLower.startsWith("nvidia");
      if (!gpuVendorLower.startsWith("ati") && !gpuVendorLower.startsWith("amd")) {
         boolean isAmd = false;
      } else {
         boolean isAmd = true;
      }

      boolean isIntel = gpuVendorLower.startsWith("intel");
      boolean isApple = gpuVendorLower.startsWith("apple");
      Objects.requireNonNull(config, "Config not loaded yet");
      Objects.requireNonNull(runtimeConfig, "Runtime config not created yet");
      runtimeConfig.fix_slow_buffer_upload_on_apple_gpu = runtimeConfig.fix_slow_buffer_upload_on_apple_gpu
         & (
            isApple
               && backendName.equals("OpenGL")
               && !deviceInfo.underlyingExtensions().contains("GL_ARB_direct_state_access")
               && !deviceInfo.underlyingExtensions().contains("GL_ARB_buffer_storage")
         );
      if (runtimeConfig.avoid_redundant_framebuffer_switching
         && !config.debug_only_and_not_recommended_disable_hardware_conflict_handling
         && isIntel
         && backendName.equals("OpenGL")
         && (gpuModel.contains("UHD Graphics") || gpuModel.contains("Xe Graphics"))) {
         LOGGER.warn("Intel UHD Graphics or Intel Xe Graphics detected. Force disabling redundant framebuffer switching optimization.");
         runtimeConfig.avoid_redundant_framebuffer_switching = false;
      }
   }

   public static void lateInit() {
      if (config.experimental_sign_text_buffering) {
         signTextCache = new SignTextCache();
         if (PlatformService.INSTANCE.getModVersion("neoforge").isEmpty()) {
            ((ReloadableResourceManager)Minecraft.getInstance().getResourceManager()).registerReloadListener(signTextCache);
         }
      }
   }

   public static void onLevelChange() {
      if (signTextCache != null) {
         signTextCache.clearCache();
      }
   }

   public static void loadConfig() {
      Path configFile = PlatformService.INSTANCE.getConfigDirectory().resolve("immediatelyfast.json");
      if (Files.isRegularFile(configFile)) {
         try {
            config = (ImmediatelyFastConfig)new Gson().fromJson(Files.readString(configFile), ImmediatelyFastConfig.class);
         } catch (Throwable e) {
            LOGGER.error("Failed to load ImmediatelyFast config. Resetting it.", e);
         }
      }

      if (config == null) {
         config = new ImmediatelyFastConfig();
      }

      if (!MathUtil.mathIsPoT(config.font_atlas_size)) {
         LOGGER.warn("Font atlas size " + config.font_atlas_size + " is not a power of two! Rounding up to the next power of two.");
         config.font_atlas_size = MathUtil.mathRoundPoT(config.font_atlas_size);
      }

      if (!MathUtil.mathIsPoT(config.map_atlas_size)) {
         LOGGER.warn("Map atlas size " + config.map_atlas_size + " is not a power of two! Rounding up to the next power of two.");
         config.map_atlas_size = MathUtil.mathRoundPoT(config.map_atlas_size);
      }

      if (!MathUtil.mathIsPoT(config.experimental_sign_atlas_size)) {
         LOGGER.warn("Sign atlas size " + config.experimental_sign_atlas_size + " is not a power of two! Rounding up to the next power of two.");
         config.experimental_sign_atlas_size = MathUtil.mathRoundPoT(config.experimental_sign_atlas_size);
      }

      try {
         Files.writeString(configFile, new GsonBuilder().setPrettyPrinting().create().toJson(config));
      } catch (Throwable e) {
         LOGGER.error("Failed to save ImmediatelyFast config.", e);
      }
   }

   public static void createRuntimeConfig() {
      runtimeConfig = new ImmediatelyFastRuntimeConfig(config);
   }
}
