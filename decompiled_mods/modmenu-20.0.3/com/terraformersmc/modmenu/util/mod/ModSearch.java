package com.terraformersmc.modmenu.util.mod;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.client.resources.language.I18n;

public class ModSearch {
   public static boolean validSearchQuery(String query) {
      return query != null && !query.isEmpty();
   }

   public static List<Mod> search(ModsScreen screen, String query, List<Mod> candidates) {
      return !validSearchQuery(query)
         ? candidates
         : candidates.stream()
            .map(modContainer -> Map.entry(modContainer, passesFilters(screen, modContainer, query.toLowerCase(Locale.ROOT))))
            .filter(pair -> pair.getValue() > 0)
            .sorted(Comparator.comparingInt(Entry::getValue).reversed())
            .map(Entry::getKey)
            .collect(Collectors.toList());
   }

   private static int passesFilters(ModsScreen screen, Mod mod, String query) {
      String modId = mod.getId();
      String modName = mod.getName();
      String modTranslatedName = mod.getTranslatedName();
      String modDescription = mod.getDescription();
      String modSummary = mod.getSummary();
      String library = I18n.get("modmenu.searchTerms.library", new Object[0]);
      String patchwork = I18n.get("modmenu.searchTerms.patchwork", new Object[0]);
      String modpack = I18n.get("modmenu.searchTerms.modpack", new Object[0]);
      String deprecated = I18n.get("modmenu.searchTerms.deprecated", new Object[0]);
      String clientside = I18n.get("modmenu.searchTerms.clientside", new Object[0]);
      String configurable = I18n.get("modmenu.searchTerms.configurable", new Object[0]);
      String hasUpdate = I18n.get("modmenu.searchTerms.hasUpdate", new Object[0]);
      if (mod.isHidden() || ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(mod, ModMenu.hasConfigScreen(mod.getId()))) {
         return 0;
      }

      if (!modName.toLowerCase(Locale.ROOT).contains(query)
         && !modTranslatedName.toLowerCase(Locale.ROOT).contains(query)
         && !modId.toLowerCase(Locale.ROOT).contains(query)) {
         if (!modDescription.toLowerCase(Locale.ROOT).contains(query)
            && !modSummary.toLowerCase(Locale.ROOT).contains(query)
            && !authorMatches(mod, query)
            && (!library.contains(query) || !mod.getBadges().contains(Mod.Badge.LIBRARY))
            && (!patchwork.contains(query) || !mod.getBadges().contains(Mod.Badge.PATCHWORK_FORGE))
            && (!modpack.contains(query) || !mod.getBadges().contains(Mod.Badge.MODPACK))
            && (!deprecated.contains(query) || !mod.getBadges().contains(Mod.Badge.DEPRECATED))
            && (!clientside.contains(query) || !mod.getBadges().contains(Mod.Badge.CLIENT))
            && (!configurable.contains(query) || !screen.getModHasConfigScreen(modId))
            && (!hasUpdate.contains(query) || !mod.hasUpdate())) {
            if (ModMenu.PARENT_MAP.keySet().contains(mod)) {
               for (Mod child : ModMenu.PARENT_MAP.get(mod)) {
                  int result = passesFilters(screen, child, query);
                  if (result > 0) {
                     return result;
                  }
               }
            }

            return 0;
         } else {
            return 1;
         }
      } else {
         return query.length() >= 3 ? 2 : 1;
      }
   }

   private static boolean authorMatches(Mod mod, String query) {
      return mod.getAuthors().stream().map(s -> s.toLowerCase(Locale.ROOT)).anyMatch(s -> s.contains(query.toLowerCase(Locale.ROOT)));
   }
}
