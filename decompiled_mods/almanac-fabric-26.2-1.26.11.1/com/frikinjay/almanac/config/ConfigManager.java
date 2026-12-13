package com.frikinjay.almanac.config;

import com.frikinjay.almanac.Constants;
import com.google.gson.JsonSyntaxException;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigManager {
   private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

   public static <T> T loadConfig(File configFile, Class<T> configClass, Supplier<T> defaults) {
      T config = loadConfigFromFile(configFile, configClass, defaults);
      if (config != null) {
         Constants.CONFIG_ENTRIES.put(configFile.getName(), new ConfigEntry<>(config, configClass, defaults, configFile));
      }

      return config;
   }

   public static <T> T loadConfigFromFile(File configFile, Class<T> configClass, Supplier<T> defaults) {
      if (!configFile.exists()) {
         Constants.LOG.info("Config file {} does not exist, creating default", configFile.getName());
         T defaultConfig = defaults.get();
         saveConfig(configFile, defaultConfig);
         return defaultConfig;
      }

      try (Reader reader = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8)) {
         T config = (T)Constants.GSON.fromJson(reader, configClass);
         if (config == null) {
            Constants.LOG.error("Config file {} is empty or invalid, backing up and loading defaults", configFile.getName());
            backupCorruptedConfig(configFile);
            return createAndSaveDefaultConfig(configFile, defaults);
         } else {
            Constants.LOG.debug("Successfully loaded config from {}", configFile.getName());
            return config;
         }
      } catch (JsonSyntaxException e) {
         Constants.LOG.error("Config file {} is corrupted (invalid JSON syntax), backing up and loading defaults", configFile.getName());
         Constants.LOG.error("JSON parse error: {}", e.getMessage());
         backupCorruptedConfig(configFile);
         return createAndSaveDefaultConfig(configFile, defaults);
      } catch (IOException e) {
         Constants.LOG.error("Failed to read config file {}, loading defaults", configFile.getName(), e);
         return defaults.get();
      } catch (Exception e) {
         Constants.LOG.error("Unexpected error loading config file {}, backing up and loading defaults", configFile.getName(), e);
         backupCorruptedConfig(configFile);
         return createAndSaveDefaultConfig(configFile, defaults);
      }
   }

   private static <T> T createAndSaveDefaultConfig(File configFile, Supplier<T> defaults) {
      T defaultConfig = defaults.get();
      saveConfig(configFile, defaultConfig);
      Constants.LOG.info("Created new default config file: {}", configFile.getName());
      return defaultConfig;
   }

   private static void backupCorruptedConfig(File configFile) {
      try {
         String timestamp = LocalDateTime.now().format(BACKUP_STAMP);
         String backupName = configFile.getName() + ".corrupted." + timestamp;
         File backupFile = new File(configFile.getParent(), backupName);
         Files.copy(configFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
         Constants.LOG.warn("Backed up corrupted config to: {}", backupFile.getName());
         if (!configFile.delete()) {
            Constants.LOG.warn("Could not delete corrupted config file, new config may not save properly");
         }
      } catch (IOException e) {
         Constants.LOG.error("Failed to backup corrupted config file {}", configFile.getName(), e);
      }
   }

   public static void saveConfig(File configFile, Object config) {
      if (config == null) {
         Constants.LOG.warn("Attempted to save null config to {}", configFile.getName());
      } else {
         File parentDir = configFile.getParentFile();
         if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            Constants.LOG.error("Failed to create config directory: {}", parentDir.getPath());
         } else {
            Path target = configFile.toPath();
            Path tmp = target.resolveSibling(configFile.getName() + ".tmp");

            try {
               try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                  Constants.GSON.toJson(config, writer);
               }

               try {
                  Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
               } catch (IOException atomicUnsupported) {
                  Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
               }

               Constants.LOG.debug("Successfully saved config to {}", configFile.getName());
            } catch (IOException e) {
               Constants.LOG.error("Failed to save config to {}", configFile.getName(), e);
            }
         }
      }
   }

   public static <T> void reloadConfig(String configName) {
      ConfigEntry<T> configEntry = (ConfigEntry<T>)Constants.CONFIG_ENTRIES.get(configName);
      if (configEntry == null) {
         Constants.LOG.warn("Config not found: {}", configName);
      } else {
         Constants.LOG.info("Reloading config: {}", configName);
         T newConfig = loadConfigFromFile(configEntry.configFile, configEntry.configClass, configEntry.defaults);
         if (newConfig == null) {
            Constants.LOG.error("Failed to reload config: {}, keeping old configuration", configName);
         } else {
            configEntry.updateConfig(newConfig);
            configEntry.notifyListeners(newConfig);
            Constants.LOG.info("Successfully reloaded config: {}", configName);
         }
      }
   }

   public static <T> void addConfigChangeListener(File configFile, Consumer<T> listener) {
      ConfigEntry<T> entry = (ConfigEntry<T>)Constants.CONFIG_ENTRIES.get(configFile.getName());
      if (entry != null) {
         entry.addListener(listener);
      }
   }

   public static Set<String> getConfigEntryNames() {
      return Constants.CONFIG_ENTRIES.keySet();
   }

   public static File getConfigFile(String configName) {
      ConfigEntry<?> entry = Constants.CONFIG_ENTRIES.get(configName);
      return entry != null ? entry.configFile : null;
   }

   public static Class<?> getConfigClass(String configName) {
      ConfigEntry<?> entry = Constants.CONFIG_ENTRIES.get(configName);
      return entry != null ? entry.configClass : null;
   }
}
