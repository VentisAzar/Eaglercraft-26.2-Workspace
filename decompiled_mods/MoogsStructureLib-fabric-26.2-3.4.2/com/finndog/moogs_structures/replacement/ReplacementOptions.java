package com.finndog.moogs_structures.replacement;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.google.gson.JsonObject;
import java.util.Set;

public record ReplacementOptions(boolean aliasLookups, boolean inheritSpawnOverrides, boolean redirectLocate, boolean mirrorTags) {
   public static final ReplacementOptions DEFAULTS = new ReplacementOptions(true, true, true, true);
   private static final String ALIAS_LOOKUPS = "alias_lookups";
   private static final String INHERIT_SPAWN_OVERRIDES = "inherit_spawn_overrides";
   private static final String REDIRECT_LOCATE = "redirect_locate";
   private static final String MIRROR_TAGS = "mirror_tags";
   private static final Set<String> KNOWN_KEYS = Set.of("alias_lookups", "inherit_spawn_overrides", "redirect_locate", "mirror_tags");

   public static ReplacementOptions parse(JsonObject options, String modid, String presetId) {
      if (options == null) {
         return DEFAULTS;
      }

      for (String key : options.keySet()) {
         if (!KNOWN_KEYS.contains(key)) {
            MoogsStructuresCommon.LOGGER.warn("Moogs Structures: unknown replacement option '{}' in preset '{}' of '{}', ignoring it", key, presetId, modid);
         }
      }

      return new ReplacementOptions(
         flag(options, "alias_lookups"), flag(options, "inherit_spawn_overrides"), flag(options, "redirect_locate"), flag(options, "mirror_tags")
      );
   }

   private static boolean flag(JsonObject options, String key) {
      return options.has(key) && options.get(key).isJsonPrimitive() ? options.get(key).getAsBoolean() : true;
   }
}
