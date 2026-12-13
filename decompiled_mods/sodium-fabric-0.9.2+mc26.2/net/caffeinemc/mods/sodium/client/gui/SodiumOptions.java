package net.caffeinemc.mods.sodium.client.gui;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.caffeinemc.mods.sodium.client.render.chunk.DeferMode;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.QuadSplittingMode;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.util.FileUtil;

public class SodiumOptions {
   private static final String DEFAULT_FILE_NAME = "sodium-options.json";
   public final SodiumOptions.QualitySettings quality = new SodiumOptions.QualitySettings();
   public final SodiumOptions.PerformanceSettings performance = new SodiumOptions.PerformanceSettings();
   public final SodiumOptions.AdvancedSettings advanced = new SodiumOptions.AdvancedSettings();
   public final SodiumOptions.DebugSettings debug = new SodiumOptions.DebugSettings();
   public final SodiumOptions.NotificationSettings notifications = new SodiumOptions.NotificationSettings();
   private boolean readOnly;
   private static final Gson GSON = new GsonBuilder()
      .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
      .setPrettyPrinting()
      .excludeFieldsWithModifiers(new int[]{2})
      .create();

   private SodiumOptions() {
   }

   public static SodiumOptions defaults() {
      return new SodiumOptions();
   }

   public static SodiumOptions loadFromDisk() {
      Path path = getConfigPath();
      SodiumOptions config;
      if (Files.exists(path)) {
         try (FileReader reader = new FileReader(path.toFile())) {
            config = (SodiumOptions)GSON.fromJson(reader, SodiumOptions.class);
         } catch (IOException e) {
            throw new RuntimeException("Could not parse config", e);
         }
      } else {
         config = new SodiumOptions();
      }

      try {
         writeToDisk(config);
         return config;
      } catch (IOException e) {
         throw new RuntimeException("Couldn't update config file", e);
      }
   }

   private static Path getConfigPath() {
      return PlatformRuntimeInformation.getInstance().getConfigDirectory().resolve("sodium-options.json");
   }

   public static void writeToDisk(SodiumOptions config) throws IOException {
      if (config.isReadOnly()) {
         throw new IOException("Config file is read-only");
      }

      Path path = getConfigPath();
      Path dir = path.getParent();
      if (!Files.exists(dir)) {
         Files.createDirectories(dir);
      } else if (!Files.isDirectory(dir)) {
         throw new IOException("Not a directory: " + dir);
      }

      FileUtil.writeTextRobustly(GSON.toJson(config), path);
   }

   public boolean isReadOnly() {
      return this.readOnly;
   }

   public void setReadOnly() {
      this.readOnly = true;
   }

   public static class AdvancedSettings {
      public boolean enableMemoryTracing = false;
   }

   public static class DebugSettings {
      public boolean terrainSortingEnabled = true;
   }

   public static class NotificationSettings {
      public boolean hasClearedDonationButton = false;
      public boolean hasSeenDonationPrompt = false;
      public boolean hasEditedFullscreenOption = false;
   }

   public static class PerformanceSettings {
      public int chunkBuilderThreads = 0;
      public DeferMode chunkBuildDeferMode = DeferMode.ALWAYS;
      public boolean animateOnlyVisibleTextures = true;
      public boolean useEntityCulling = true;
      public boolean useFogOcclusion = true;
      public boolean useBlockFaceCulling = true;
      public boolean useNoErrorGLContext = true;
      public QuadSplittingMode quadSplittingMode = QuadSplittingMode.SAFE;
   }

   public static class QualitySettings {
      public boolean hiddenFluidCulling = true;
      public boolean improvedFluidShaping = false;
      public boolean useClosestPointEntitySort = false;
      public FilterMode pixelFilteringMode = FilterMode.NEAREST;
   }
}
