package net.fabricmc.fabric.impl.tag.convention.v2;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TranslationConventionLogWarnings implements ModInitializer {
   private static final Logger LOGGER = LoggerFactory.getLogger(TranslationConventionLogWarnings.class);
   private static final TranslationConventionLogWarnings.LogWarningMode LOG_UNTRANSLATED_WARNING_MODE = setupLogWarningModeProperty();

   private static TranslationConventionLogWarnings.LogWarningMode setupLogWarningModeProperty() {
      TranslationConventionLogWarnings.LogWarningMode defaultMode = FabricLoader.getInstance().isDevelopmentEnvironment()
         ? TranslationConventionLogWarnings.LogWarningMode.SHORT
         : TranslationConventionLogWarnings.LogWarningMode.SILENCED;
      String property = System.getProperty("fabric-tag-conventions-v2.missingTagTranslationWarning", defaultMode.name()).toUpperCase(Locale.ROOT);

      try {
         return TranslationConventionLogWarnings.LogWarningMode.valueOf(property);
      } catch (Exception e) {
         LOGGER.error("Unknown entry `{}` for property `fabric-tag-conventions-v2.missingTagTranslationWarning`.", property);
         return TranslationConventionLogWarnings.LogWarningMode.SILENCED;
      }
   }

   public void onInitialize() {
      if (LOG_UNTRANSLATED_WARNING_MODE != TranslationConventionLogWarnings.LogWarningMode.SILENCED) {
         setupUntranslatedItemTagWarning();
      }
   }

   private static void setupUntranslatedItemTagWarning() {
      ServerLifecycleEvents.SERVER_STARTED
         .register(
            (ServerStarted)server -> {
               Language language = Language.getInstance();
               Registry<Item> itemRegistry = server.registryAccess().lookupOrThrow(Registries.ITEM);
               List<TagKey<Item>> untranslatedItemTags = new ObjectArrayList();
               itemRegistry.getTags().forEach(itemTagKey -> {
                  if (!itemTagKey.key().location().getNamespace().equals("minecraft")) {
                     if (!language.has(itemTagKey.key().getTranslationKey())) {
                        untranslatedItemTags.add(itemTagKey.key());
                     }
                  }
               });
               if (!untranslatedItemTags.isEmpty()) {
                  StringBuilder stringBuilder = new StringBuilder();
                  stringBuilder.append(
                     "\n\tDev warning - Untranslated Item Tags detected. Please translate your item tags so other mods such as recipe viewers can properly display your tag's name.\n\tThe format desired is tag.item.<namespace>.<path> for the translation key with slashes in path turned into periods.\n\tTo disable this message, set this system property in your runs: `-Dfabric-tag-conventions-v2.missingTagTranslationWarning=SILENCED`.\n\tTo see individual untranslated item tags found, set the system property to `-Dfabric-tag-conventions-v2.missingTagTranslationWarning=VERBOSE`.\n\tDefault is `SHORT`.\n"
                  );
                  if (LOG_UNTRANSLATED_WARNING_MODE.verbose()) {
                     stringBuilder.append("\nUntranslated item tags:");

                     for (TagKey<Item> tagKey : untranslatedItemTags) {
                        stringBuilder.append("\n     ").append(tagKey.location());
                     }
                  }

                  LOGGER.warn(stringBuilder.toString());
                  if (LOG_UNTRANSLATED_WARNING_MODE == TranslationConventionLogWarnings.LogWarningMode.FAIL) {
                     throw new RuntimeException("Tag translation validation failed");
                  }
               }
            }
         );
   }

   private enum LogWarningMode {
      SILENCED,
      SHORT,
      VERBOSE,
      FAIL;

      boolean verbose() {
         return this == VERBOSE || this == FAIL;
      }
   }
}
