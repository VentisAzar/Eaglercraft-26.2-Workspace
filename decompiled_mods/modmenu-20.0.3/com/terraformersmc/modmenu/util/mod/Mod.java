package com.terraformersmc.modmenu.util.mod;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.TextPlaceholderApiCompat;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.mod.fabric.FabricIconHandler;
import eu.pb4.placeholders.api.ParserContext;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Mod {
   @NotNull
   String getId();

   @NotNull
   String getName();

   @NotNull
   default String getTranslatedName() {
      String translationKey = "modmenu.nameTranslation." + this.getId();
      return (this.getId().equals("minecraft") || this.getId().equals("java") || ModMenuConfig.TRANSLATE_NAMES.getValue())
            && Language.getInstance().has(translationKey)
         ? I18n.get(translationKey, new Object[0])
         : this.getName();
   }

   @NotNull
   DynamicTexture getIcon(FabricIconHandler var1, int var2);

   @NotNull
   default String getSummary() {
      String string = this.getTranslatedSummary();
      return ModMenu.TEXT_PLACEHOLDER_COMPAT ? TextPlaceholderApiCompat.PARSER.parseComponent(string, ParserContext.of()).getString() : string;
   }

   @NotNull
   default String getTranslatedSummary() {
      String translationKey = "modmenu.summaryTranslation." + this.getId();
      return (this.getId().equals("minecraft") || this.getId().equals("java") || ModMenuConfig.TRANSLATE_DESCRIPTIONS.getValue())
            && Language.getInstance().has(translationKey)
         ? I18n.get(translationKey, new Object[0])
         : this.getTranslatedDescription();
   }

   @NotNull
   String getDescription();

   @NotNull
   default String getTranslatedDescription() {
      String translatableDescriptionKey = "modmenu.descriptionTranslation." + this.getId();
      return (this.getId().equals("minecraft") || this.getId().equals("java") || ModMenuConfig.TRANSLATE_DESCRIPTIONS.getValue())
            && Language.getInstance().has(translatableDescriptionKey)
         ? I18n.get(translatableDescriptionKey, new Object[0])
         : this.getDescription();
   }

   default Component getFormattedDescription() {
      String string = this.getTranslatedDescription();
      return (Component)(ModMenu.TEXT_PLACEHOLDER_COMPAT
         ? TextPlaceholderApiCompat.PARSER.parseComponent(string, ParserContext.of())
         : Component.literal(string));
   }

   @NotNull
   String getVersion();

   @NotNull
   String getPrefixedVersion();

   @NotNull
   List<String> getAuthors();

   ContactInformation getContact(String var1);

   @NotNull
   Map<String, Collection<String>> getContributors();

   @NotNull
   SortedMap<String, Set<String>> getCredits();

   @NotNull
   Set<Mod.Badge> getBadges();

   @Nullable
   String getWebsite();

   @Nullable
   String getIssueTracker();

   @Nullable
   String getSource();

   @Nullable
   String getParent();

   @NotNull
   Set<String> getLicense();

   @NotNull
   Map<String, String> getLinks();

   boolean isReal();

   boolean allowsUpdateChecks();

   @Nullable
   UpdateChecker getUpdateChecker();

   void setUpdateChecker(@Nullable UpdateChecker var1);

   @Nullable
   UpdateInfo getUpdateInfo();

   void setUpdateInfo(@Nullable UpdateInfo var1);

   default boolean hasUpdate() {
      UpdateInfo updateInfo = this.getUpdateInfo();
      return updateInfo == null
         ? false
         : updateInfo.isUpdateAvailable() && updateInfo.getUpdateChannel().compareTo(ModMenuConfig.UPDATE_CHANNEL.getValue()) >= 0;
   }

   @Nullable
   default String getSha512Hash() throws IOException {
      return null;
   }

   void setChildHasUpdate();

   boolean getChildHasUpdate();

   boolean isHidden();

   enum Badge {
      LIBRARY("modmenu.badge.library", -15698860, -16172759, "library"),
      CLIENT("modmenu.badge.clientsideOnly", -13939844, -15848875, null),
      DEPRECATED("modmenu.badge.deprecated", -8121306, -11334633, "deprecated"),
      PATCHWORK_FORGE("modmenu.badge.forge", -14734014, -15722719, null),
      MODPACK("modmenu.badge.modpack", -8770692, -11465388, null),
      MINECRAFT("modmenu.badge.minecraft", -9474966, -13553617, null);

      private final Component text;
      private final int outlineColor;
      private final int fillColor;
      private final String key;
      private static final Map<String, Mod.Badge> KEY_MAP = new HashMap<>();

      Badge(String translationKey, int outlineColor, int fillColor, String key) {
         this.text = Component.translatable(translationKey);
         this.outlineColor = outlineColor;
         this.fillColor = fillColor;
         this.key = key;
      }

      public Component getText() {
         return this.text;
      }

      public int getOutlineColor() {
         return this.outlineColor;
      }

      public int getFillColor() {
         return this.fillColor;
      }

      public static Set<Mod.Badge> convert(Set<String> badgeKeys, String modId) {
         return badgeKeys.stream().map(key -> {
            if (!KEY_MAP.containsKey(key)) {
               ModMenu.LOGGER.warn("Skipping unknown badge key '{}' specified by mod '{}'", key, modId);
            }

            return KEY_MAP.get(key);
         }).filter(Objects::nonNull).collect(Collectors.toSet());
      }

      static {
         Arrays.stream(values()).forEach(badge -> KEY_MAP.put(badge.key, badge));
      }
   }
}
