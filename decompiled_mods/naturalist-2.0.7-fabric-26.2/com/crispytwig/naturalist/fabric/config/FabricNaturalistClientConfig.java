package com.crispytwig.naturalist.fabric.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricNaturalistClientConfig {
   private static boolean glowGoopTooltip = true;

   private FabricNaturalistClientConfig() {
   }

   public static void load() {
      Path path = FabricLoader.getInstance().getConfigDir().resolve("naturalist-client.properties");
      Properties properties = new Properties();
      properties.setProperty("glow_goop_tooltip", "true");
      if (Files.exists(path)) {
         try (Reader reader = Files.newBufferedReader(path)) {
            properties.load(reader);
         } catch (IOException var10) {
         }
      }

      glowGoopTooltip = Boolean.parseBoolean(properties.getProperty("glow_goop_tooltip"));

      try (Writer writer = Files.newBufferedWriter(path)) {
         properties.store(writer, "Naturalist Client Config");
      } catch (IOException var8) {
      }
   }

   public static boolean isGlowGoopTooltipEnabled() {
      return glowGoopTooltip;
   }
}
