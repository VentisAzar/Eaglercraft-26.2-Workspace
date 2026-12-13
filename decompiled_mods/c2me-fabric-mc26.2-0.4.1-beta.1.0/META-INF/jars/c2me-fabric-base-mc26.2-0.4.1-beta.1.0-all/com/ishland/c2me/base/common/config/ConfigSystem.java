package com.ishland.c2me.base.common.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.CommentedConfig.Entry;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.ishland.c2me.base.common.util.BooleanUtils;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.CustomValue.CvType;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigSystem {
   public static final Logger LOGGER = LoggerFactory.getLogger("C2ME Config System");
   private static final long CURRENT_CONFIG_VERSION = 3L;
   private static final Supplier<CommentedFileConfig> configSupplier = () -> (CommentedFileConfig)CommentedFileConfig.builder(
         FabricLoader.getInstance().getConfigDir().resolve("c2me.toml")
      )
      .preserveInsertionOrder()
      .sync()
      .build();
   private static final CommentedFileConfig CONFIG;
   private static final HashSet<String> visitedConfig = new HashSet<>();

   public static void flushConfig() {
      purgeUnusedRecursively("", CONFIG);
      CONFIG.save();
   }

   private static void purgeUnusedRecursively(String prefix, CommentedConfig config) {
      Iterator<? extends Entry> iterator = config.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry entry = iterator.next();
         String key = prefix + "." + entry.getKey();
         if (entry.getValue() instanceof CommentedConfig child) {
            purgeUnusedRecursively(key, child);
            if (child.isEmpty()) {
               LOGGER.info("Removing config entry {} because it is not used", key);
               iterator.remove();
            }
         } else if (!visitedConfig.contains(key.substring(".".length()))) {
            LOGGER.info("Removing config entry {} because it is not used", key);
            iterator.remove();
         }
      }
   }

   static {
      CommentedFileConfig config = configSupplier.get();

      try {
         config.load();
      } catch (Throwable t) {
         config = configSupplier.get();
         config.save();
      }

      Updaters.update(config);
      if (config.getInt("version") != 3L) {
         config.clear();
         LOGGER.warn("Config version mismatch, resetting config");
         config.set("version", 3L);
      }

      visitedConfig.add("version");
      CONFIG = config;
   }

   public static class ConfigAccessor {
      private static final String propertyPrefix = "c2me.base.config.override.";
      private final StringBuilder incompatibilityReason = new StringBuilder();
      private String key;
      private String comment;
      private boolean incompatibilityDetected;

      public ConfigSystem.ConfigAccessor key(String key) {
         this.key = key;
         this.markVisited();
         return this;
      }

      public ConfigSystem.ConfigAccessor comment(String comment) {
         this.comment = comment;
         return this;
      }

      public ConfigSystem.ConfigAccessor incompatibleMod(String modId, String predicate) {
         try {
            Optional<ModContainer> optional = FabricLoader.getInstance().getModContainer(modId);
            if (optional.isPresent()) {
               ModContainer modContainer = optional.get();
               Version version = modContainer.getMetadata().getVersion();
               VersionPredicate versionPredicate = VersionPredicate.parse(predicate);
               if (versionPredicate.test(version)) {
                  String reason = String.format("Incompatible with %s@%s (%s) (defined in c2me)", modId, version.getFriendlyString(), predicate);
                  this.disableConfigWithReason(reason);
               }
            }

            return this;
         } catch (Throwable t) {
            throw new IllegalArgumentException(t);
         }
      }

      public long getLong(long def, long incompatibleDef, ConfigSystem.LongChecks... checks) {
         this.findModDefinedIncompatibility();
         String systemPropertyOverride = this.getSystemPropertyOverride();
         Object configured = systemPropertyOverride != null ? systemPropertyOverride : ConfigSystem.CONFIG.get(this.key);
         boolean isDefaultValue;
         if (configured != null) {
            if (String.valueOf(configured).equals("default")) {
               isDefaultValue = true;
            } else if (!(configured instanceof Number)) {
               try {
                  ConfigSystem.CONFIG.set(this.key, Long.valueOf(String.valueOf(configured)));
                  isDefaultValue = false;
               } catch (NumberFormatException e) {
                  ConfigSystem.LOGGER.warn("Invalid configured value: {} -> {}", this.key, configured);
                  ConfigSystem.CONFIG.remove(this.key);
                  isDefaultValue = true;
               }
            } else {
               isDefaultValue = false;
            }
         } else {
            isDefaultValue = true;
         }

         this.generateDefaultEntry(def, incompatibleDef);
         if (this.incompatibilityDetected) {
            return incompatibleDef;
         }

         long configLong = isDefaultValue ? def : ConfigSystem.CONFIG.getLong(this.key);
         if (this.checkConfig(configLong, checks)) {
            if (!isDefaultValue) {
               this.logChanged(def, configLong);
            }

            return configLong;
         } else {
            ConfigSystem.CONFIG.remove(this.key);
            this.generateDefaultEntry(def, incompatibleDef);
            return def;
         }
      }

      private boolean checkConfig(long value, ConfigSystem.LongChecks... checks) {
         for (ConfigSystem.LongChecks check : checks) {
            if (!check.test(value)) {
               return false;
            }
         }

         return true;
      }

      public boolean getBoolean(boolean def, boolean incompatibleDef) {
         this.findModDefinedIncompatibility();
         String systemPropertyOverride = this.getSystemPropertyOverride();
         Object configured = systemPropertyOverride != null ? systemPropertyOverride : ConfigSystem.CONFIG.get(this.key);
         boolean isDefaultValue;
         if (configured != null) {
            if (String.valueOf(configured).equals("default")) {
               isDefaultValue = true;
            } else if (!(configured instanceof Boolean)) {
               try {
                  ConfigSystem.CONFIG.set(this.key, BooleanUtils.parseBoolean(String.valueOf(configured)));
                  isDefaultValue = false;
               } catch (BooleanUtils.BooleanFormatException e) {
                  ConfigSystem.LOGGER.warn("Invalid configured value: {} -> {}", this.key, configured);
                  ConfigSystem.CONFIG.remove(this.key);
                  isDefaultValue = true;
               }
            } else {
               isDefaultValue = false;
            }
         } else {
            isDefaultValue = true;
         }

         this.generateDefaultEntry(def, incompatibleDef);
         boolean b = this.incompatibilityDetected ? incompatibleDef : (isDefaultValue ? def : (Boolean)ConfigSystem.CONFIG.get(this.key));
         if (!isDefaultValue) {
            this.logChanged(def, b);
         }

         return b;
      }

      public <T extends Enum<T>> T getEnum(Class<T> enumClass, T def, T incompatibleDef) {
         this.findModDefinedIncompatibility();
         String systemPropertyOverride = this.getSystemPropertyOverride();
         Object configured = systemPropertyOverride != null ? systemPropertyOverride : ConfigSystem.CONFIG.get(this.key);
         boolean isDefaultValue;
         if (configured != null) {
            if (String.valueOf(configured).equals("default")) {
               isDefaultValue = true;
            } else {
               try {
                  ConfigSystem.CONFIG.set(this.key, Enum.valueOf(enumClass, String.valueOf(configured)));
                  isDefaultValue = false;
               } catch (IllegalArgumentException e) {
                  ConfigSystem.LOGGER.warn("Invalid configured value: {} -> {}", this.key, configured);
                  ConfigSystem.CONFIG.remove(this.key);
                  isDefaultValue = true;
               }
            }
         } else {
            isDefaultValue = true;
         }

         this.generateDefaultEntry(def, incompatibleDef);
         T t = (T)(this.incompatibilityDetected ? incompatibleDef : (isDefaultValue ? def : ConfigSystem.CONFIG.getEnum(this.key, enumClass)));
         if (!isDefaultValue) {
            this.logChanged(def, t);
         }

         return t;
      }

      public String getString(String def, String incompatibleDef) {
         this.findModDefinedIncompatibility();
         String systemPropertyOverride = this.getSystemPropertyOverride();
         Object configured = systemPropertyOverride != null ? systemPropertyOverride : ConfigSystem.CONFIG.get(this.key);
         boolean isDefaultValue;
         if (configured != null) {
            if (String.valueOf(configured).equals("default")) {
               isDefaultValue = true;
            } else if (!(configured instanceof String)) {
               ConfigSystem.CONFIG.set(this.key, String.valueOf(configured));
               isDefaultValue = false;
            } else {
               isDefaultValue = false;
            }
         } else {
            isDefaultValue = true;
         }

         this.generateDefaultEntry(def, incompatibleDef);
         String s = this.incompatibilityDetected ? incompatibleDef : (isDefaultValue ? def : (String)ConfigSystem.CONFIG.get(this.key));
         if (!isDefaultValue) {
            this.logChanged(def, s);
         }

         return s;
      }

      private void findModDefinedIncompatibility() {
         for (ModContainer modContainer : FabricLoader.getInstance().getAllMods()) {
            CustomValue incompatibilitiesValue = modContainer.getMetadata().getCustomValue("c2me:incompatibleConfig");
            if (incompatibilitiesValue != null && incompatibilitiesValue.getType() == CvType.ARRAY) {
               for (CustomValue value : incompatibilitiesValue.getAsArray()) {
                  if (value.getType() == CvType.STRING && value.getAsString().equals(this.key)) {
                     String reason = String.format(
                        "Incompatible with %s@%s (defined in %s)",
                        modContainer.getMetadata().getId(),
                        modContainer.getMetadata().getVersion().getFriendlyString(),
                        modContainer.getMetadata().getId()
                     );
                     this.disableConfigWithReason(reason);
                  }
               }
            }
         }
      }

      private String getSystemPropertyOverride() {
         String property = System.getProperty("c2me.base.config.override." + this.key);
         if (property != null) {
            ConfigSystem.LOGGER.info("Setting {} to {} (defined in system property)", this.key, property);
         }

         return property;
      }

      private void disableConfigWithReason(String reason) {
         this.incompatibilityReason.append("\n ").append(reason);
         if (!Boolean.getBoolean("com.ishland.c2me.base.config.ignoreIncompatibility")) {
            ConfigSystem.LOGGER.info("Disabling config {}: {}", this.key, reason);
            this.incompatibilityDetected = true;
         } else {
            ConfigSystem.LOGGER.info("Compatibility issues ignored by system property: {}: {}", this.key, reason);
         }
      }

      private void generateDefaultEntry(Object def, Object incompatibleDef) {
         if (!ConfigSystem.CONFIG.contains(this.key)) {
            ConfigSystem.CONFIG.set(this.key, "default");
         }

         String comment = String.format(" (Default: %s) %s", def, this.comment.replace("\n", "\n "));
         if (this.incompatibilityDetected) {
            ConfigSystem.CONFIG
               .setComment(this.key, String.format("%s\n Set to %s for the following reasons: %s ", comment, incompatibleDef, this.incompatibilityReason));
         } else {
            ConfigSystem.CONFIG.setComment(this.key, comment);
         }
      }

      private void logChanged(Object def, Object config) {
         ConfigSystem.LOGGER.info("Config {} changed from {} to {}", new Object[]{this.key, String.valueOf(def), String.valueOf(config)});
      }

      private void markVisited() {
         ConfigSystem.visitedConfig.add(this.key);
      }
   }

   public enum LongChecks {
      THREAD_COUNT {
         @Override
         public boolean test(long value) {
            return value >= 1L && value <= 32767L;
         }
      },
      POSITIVE_VALUES_ONLY {
         @Override
         public boolean test(long value) {
            return value >= 1L;
         }
      },
      NON_NEGATIVE_VALUE_ONLY {
         @Override
         public boolean test(long value) {
            return value >= 0L;
         }
      };

      public abstract boolean test(long var1);
   }
}
