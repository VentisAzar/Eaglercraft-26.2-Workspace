package biomesoplenty.init;

import biomesoplenty.api.biome.BOPBiomes;
import biomesoplenty.config.GameplayConfig;
import biomesoplenty.config.GenerationConfig;
import biomesoplenty.core.BiomesOPlenty;
import biomesoplenty.util.config.JsonUtil;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import glitchcore.util.Environment;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class ModConfig {
   private static final String BIOME_CONFIG_FILE_NAME = "biome_toggles.json";
   private static Map<String, Boolean> biomeToggles;
   private static final TreeMap<String, Boolean> defaultBiomeToggles = Maps.newTreeMap();
   public static GenerationConfig generation = new GenerationConfig();
   public static GameplayConfig gameplay = new GameplayConfig();

   public static void setup() {
      createConfigDirectoryIfNecessary();
   }

   public static boolean isBiomeEnabled(ResourceKey<Biome> key) {
      if (key != null && key.identifier().getNamespace().equals("biomesoplenty")) {
         String optionName = getBiomeConfigOptionName(key);
         Map<String, Boolean> biomeToggles = getBiomeToggles();
         if (!biomeToggles.containsKey(optionName)) {
            addBiomeToggle(key);
         }

         return biomeToggles.get(optionName);
      } else {
         return false;
      }
   }

   private static Map<String, Boolean> getBiomeToggles() {
      if (biomeToggles == null) {
         createConfigDirectoryIfNecessary();
         biomeToggles = JsonUtil.getOrCreateConfigFile(
            getBOPConfigPath().toFile(), "biome_toggles.json", defaultBiomeToggles, (new TypeToken<TreeMap<String, Boolean>>() {}).getType()
         );
      }

      return biomeToggles;
   }

   private static String getBiomeConfigOptionName(ResourceKey<Biome> key) {
      return key.identifier().getPath() + "_enabled";
   }

   private static void addBiomeToggle(ResourceKey<Biome> key) {
      getBiomeToggles().put(getBiomeConfigOptionName(key), true);
      updateConfigFile();
   }

   private static void updateConfigFile() {
      JsonUtil.writeFile(getBOPConfigFile(), getBiomeToggles());
   }

   private static void createConfigDirectoryIfNecessary() {
      try {
         Files.createDirectory(getBOPConfigPath());
      } catch (FileAlreadyExistsException var1) {
      } catch (IOException e) {
         BiomesOPlenty.LOGGER.error("Failed to create biomesoplenty config directory", e);
      }
   }

   private static Path getBOPConfigPath() {
      return Environment.getConfigPath().resolve("biomesoplenty/");
   }

   private static File getBOPConfigFile() {
      return new File(getBOPConfigPath().toFile(), "biome_toggles.json");
   }

   static {
      defaultBiomeToggles.putAll(BOPBiomes.getAllBiomes().stream().collect(Collectors.toMap(ModConfig::getBiomeConfigOptionName, key -> true)));
   }
}
