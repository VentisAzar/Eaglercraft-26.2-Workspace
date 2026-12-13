package com.frikinjay.almanac.config;

import com.frikinjay.almanac.util.ItemNBTUtil;
import com.frikinjay.dungeonconfig.api.DungeonConfig;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;

public final class AlmanacConfig {
   private static final String CATEGORY = "NBT Fix";
   public static final DungeonConfig CONFIG = DungeonConfig.builder("almanac")
      .displayName("Almanac")
      .migrateFrom(new String[]{"almanac-nbtFix.json5", "almanac-local.toml", "almanac-common.toml"})
      .migrateKey("blacklist_settings.blacklist", "blacklistItems")
      .build();
   public static final com.frikinjay.dungeonconfig.api.ConfigEntry<Boolean> ENABLE_NBT_FIX = CONFIG.addBoolean(
      "enableNbtFix", "NBT Fix", false, "Toggles the empty NBT bug fix on or off."
   );
   public static final com.frikinjay.dungeonconfig.api.ConfigEntry<List<String>> BLACKLIST_ITEMS = CONFIG.add(
      new com.frikinjay.dungeonconfig.api.ConfigEntry(
            "blacklistItems",
            "Items in this list will not be modified by Almanac.\nSupports wildcard '*'. For example:\n  - 'minecraft:diamond' matches exactly 'minecraft:diamond'\n  - '*:diamond*' matches any item from any mod that contains 'diamond'\n  - 'minecraft:*' matches all items from minecraft namespace\n  - '*nec*' matches any item that contains 'nec', eg. 'necromancy:abc', 'my_mod:necklace'",
            "NBT Fix",
            List.of("alexscaves:sack_of_sating", "hexerei:*", "spelunkery:*", "minecraft:spyglass", "technicalcores:*"),
            stringList()
         )
         .withElementType(String.class)
         .withRegistry(BuiltInRegistries.ITEM)
   );

   private AlmanacConfig() {
   }

   public static void init() {
      CONFIG.onSaved(ItemNBTUtil::resetCache);
      CONFIG.load();
      ItemNBTUtil.resetCache();
   }

   public static void reload() {
      CONFIG.reload();
      CONFIG.notifySaved();
   }

   private static Class<List<String>> stringList() {
      return List.class;
   }
}
