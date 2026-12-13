package net.fabricmc.fabric.impl.client.indigo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.fabricmc.fabric.api.client.rendering.v1.FeatureRendererRegistry;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.fabric.impl.client.indigo.renderer.IndigoRenderer;
import net.fabricmc.fabric.impl.client.indigo.renderer.aocalc.AoConfig;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.ExtendedBlockModelFeatureRenderer;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.ExtendedItemFeatureRenderer;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Indigo implements ClientModInitializer {
   public static final AoConfig AMBIENT_OCCLUSION_MODE;
   public static final boolean DEBUG_COMPARE_LIGHTING;
   public static final boolean FIX_SMOOTH_LIGHTING_OFFSET;
   public static final boolean FIX_MEAN_LIGHT_CALCULATION;
   public static final boolean FIX_EXTERIOR_VERTEX_LIGHTING;
   public static final boolean FIX_LUMINOUS_AO_SHADE;
   private static final Logger LOGGER = LoggerFactory.getLogger(Indigo.class);
   private static final boolean GENERATE_CONFIG_FILE = System.getProperty("fabric.indigo.generateConfigFile") != null;

   private static boolean asBoolean(@Nullable String property, boolean defValue) {
      return asTriState(property).orElse(defValue);
   }

   private static <T extends Enum> T asEnum(@Nullable String property, T defValue) {
      if (property != null && !property.isEmpty()) {
         for (Enum obj : (Enum[])defValue.getClass().getEnumConstants()) {
            if (property.equalsIgnoreCase(obj.name())) {
               return (T)obj;
            }
         }
      }

      return defValue;
   }

   private static TriState asTriState(@Nullable String property) {
      if (property != null && !property.isEmpty()) {
         return switch (property.toLowerCase(Locale.ROOT)) {
            case "true" -> TriState.TRUE;
            case "false" -> TriState.FALSE;
            default -> TriState.DEFAULT;
         };
      } else {
         return TriState.DEFAULT;
      }
   }

   public void onInitializeClient() {
      if (IndigoMixinConfigPlugin.shouldApplyIndigo()) {
         LOGGER.info("[Indigo] Registering Indigo renderer!");
         Renderer.register(IndigoRenderer.INSTANCE);
         FeatureRendererRegistry.register(ExtendedBlockModelSubmit.TYPE, ExtendedBlockModelFeatureRenderer::new);
         FeatureRendererRegistry.register(ExtendedItemSubmit.TYPE, ExtendedItemFeatureRenderer::new);
      } else {
         LOGGER.info("[Indigo] Different rendering plugin detected; not applying Indigo.");
      }
   }

   static {
      Path configDir = FabricLoader.getInstance().getConfigDir().resolve("fabric");
      Path configFile = configDir.resolve("indigo-renderer.properties");
      boolean configExists = Files.exists(configFile);
      Properties properties = new Properties();
      if (configExists) {
         try (InputStream stream = Files.newInputStream(configFile)) {
            properties.load(stream);
         } catch (IOException e) {
            LOGGER.warn("[Indigo] Could not read property file '{}'", configFile.toAbsolutePath(), e);
         }
      }

      AMBIENT_OCCLUSION_MODE = asEnum((String)properties.computeIfAbsent("ambient-occlusion-mode", var0x -> "hybrid"), AoConfig.HYBRID);
      DEBUG_COMPARE_LIGHTING = asBoolean((String)properties.computeIfAbsent("debug-compare-lighting", var0x -> "auto"), false);
      FIX_SMOOTH_LIGHTING_OFFSET = asBoolean((String)properties.computeIfAbsent("fix-smooth-lighting-offset", var0x -> "auto"), true);
      boolean fixMeanLightCalculation = asBoolean((String)properties.computeIfAbsent("fix-mean-light-calculation", var0x -> "auto"), true);
      FIX_EXTERIOR_VERTEX_LIGHTING = asBoolean((String)properties.computeIfAbsent("fix-exterior-vertex-lighting", var0x -> "auto"), true);
      FIX_LUMINOUS_AO_SHADE = asBoolean((String)properties.computeIfAbsent("fix-luminous-block-ambient-occlusion", var0x -> "auto"), false);
      if (fixMeanLightCalculation && !FIX_SMOOTH_LIGHTING_OFFSET) {
         fixMeanLightCalculation = false;
         LOGGER.warn(
            "[Indigo] Config enabled 'fix-mean-light-calculation' but disabled 'fix-smooth-lighting-offset'; this is not supported! 'fix-mean-light-calculation' will be considered disabled."
         );
      }

      FIX_MEAN_LIGHT_CALCULATION = fixMeanLightCalculation;
      if (configExists || GENERATE_CONFIG_FILE) {
         if (!Files.exists(configDir)) {
            try {
               Files.createDirectories(configDir);
            } catch (IOException e) {
               LOGGER.warn("[Indigo] Could not create configuration directory: {}", configDir.toAbsolutePath(), e);
            }
         }

         try (OutputStream stream = Files.newOutputStream(configFile)) {
            properties.store(stream, "Fabric API Indigo properties file");
         } catch (IOException e) {
            LOGGER.warn("[Indigo] Could not store property file '{}'", configFile.toAbsolutePath(), e);
         }
      }
   }
}
