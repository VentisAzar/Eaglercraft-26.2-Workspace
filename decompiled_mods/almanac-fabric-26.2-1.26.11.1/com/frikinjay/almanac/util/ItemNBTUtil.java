package com.frikinjay.almanac.util;

import com.frikinjay.almanac.Constants;
import com.frikinjay.almanac.config.AlmanacConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public class ItemNBTUtil {
   private static volatile boolean enabled;
   private static volatile List<Pattern> blacklist = List.of();
   private static final Map<Item, Boolean> BLACKLISTED = new ConcurrentHashMap<>();

   public static boolean checkAndFix(ItemStack stack) {
      if (enabled && stack != null && !stack.isEmpty()) {
         CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
         if (data == null || !data.isEmpty()) {
            return false;
         }

         if (isBlacklisted(stack.getItem())) {
            return false;
         }

         stack.remove(DataComponents.CUSTOM_DATA);
         return true;
      } else {
         return false;
      }
   }

   private static boolean isBlacklisted(Item item) {
      List<Pattern> patterns = blacklist;
      return patterns.isEmpty() ? false : BLACKLISTED.computeIfAbsent(item, i -> {
         String id = BuiltInRegistries.ITEM.getKey(i).toString();

         for (Pattern pattern : patterns) {
            if (pattern.matcher(id).matches()) {
               return true;
            }
         }

         return false;
      });
   }

   private static Pattern wildcard(String entry) {
      StringBuilder regex = new StringBuilder();
      String[] parts = entry.split("\\*", -1);

      for (int i = 0; i < parts.length; i++) {
         if (i > 0) {
            regex.append(".*");
         }

         if (!parts[i].isEmpty()) {
            regex.append(Pattern.quote(parts[i]));
         }
      }

      return Pattern.compile(regex.toString());
   }

   public static void resetCache() {
      List<Pattern> patterns = new ArrayList<>();

      for (String entry : (List)AlmanacConfig.BLACKLIST_ITEMS.get()) {
         if (entry != null && !entry.isBlank()) {
            try {
               patterns.add(wildcard(entry.trim()));
            } catch (RuntimeException e) {
               Constants.LOG.error("Skipping invalid Almanac blacklist entry '{}'", entry, e);
            }
         }
      }

      blacklist = List.copyOf(patterns);
      BLACKLISTED.clear();
      enabled = (Boolean)AlmanacConfig.ENABLE_NBT_FIX.get();
   }

   @Deprecated
   public static void fixBug(ItemStack stack) {
      checkAndFix(stack);
   }
}
