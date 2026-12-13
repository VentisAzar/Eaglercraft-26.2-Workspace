package io.github.steveplays28.noisium.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;

public class NoisiumConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public boolean noiseChunkGenerator = true;
   public boolean generationShapeConfig = true;
   public boolean chunkSection = true;
   public boolean chainedBlockSource = true;
   public boolean useGuiGraphics = true;
   private static NoisiumConfig INSTANCE = new NoisiumConfig();

   public static NoisiumConfig get() {
      return INSTANCE;
   }

   public static void loadFromResource(Logger logger) {
      try (InputStream in = NoisiumConfig.class.getResourceAsStream("/noisium-config.json")) {
         if (in != null) {
            try (InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
               INSTANCE = (NoisiumConfig)GSON.fromJson(r, NoisiumConfig.class);
               logger.info("Loaded Noisium config from resource");
            }
         } else {
            logger.debug("Noisium config resource not found, using defaults.");
         }
      } catch (Exception e) {
         logger.warn("Failed to load Noisium config, using defaults", e);
      }
   }

   private static void loadFromResourceInternal() {
      try (InputStream in = NoisiumConfig.class.getResourceAsStream("/noisium-config.json")) {
         if (in != null) {
            try (InputStreamReader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
               INSTANCE = (NoisiumConfig)GSON.fromJson(r, NoisiumConfig.class);
            }
         }
      } catch (Exception var8) {
      }
   }

   public void update(boolean noiseChunkGenerator, boolean generationShapeConfig, boolean chunkSection, boolean chainedBlockSource, boolean useGuiGraphics) {
      this.noiseChunkGenerator = noiseChunkGenerator;
      this.generationShapeConfig = generationShapeConfig;
      this.chunkSection = chunkSection;
      this.chainedBlockSource = chainedBlockSource;
      this.useGuiGraphics = useGuiGraphics;
   }

   static {
      loadFromResourceInternal();
   }
}
