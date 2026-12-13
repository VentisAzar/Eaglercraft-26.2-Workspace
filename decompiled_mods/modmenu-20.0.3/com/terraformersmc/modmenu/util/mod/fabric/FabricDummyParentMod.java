package com.terraformersmc.modmenu.util.mod.fabric;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.mod.Mod;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FabricDummyParentMod implements Mod {
   private final String id;
   private final FabricMod host;
   private boolean childHasUpdate;

   public FabricDummyParentMod(FabricMod host, String id) {
      this.host = host;
      this.id = id;
   }

   @NotNull
   @Override
   public String getId() {
      return this.id;
   }

   @NotNull
   @Override
   public String getName() {
      FabricMod.ModMenuData.DummyParentData parentData = this.host.getModMenuData().getDummyParentData();
      if (parentData != null) {
         return parentData.getName().orElse("");
      } else {
         return this.id.equals("fabric-api") ? "Fabric API" : this.id;
      }
   }

   @NotNull
   @Override
   public DynamicTexture getIcon(FabricIconHandler iconHandler, int i) {
      String iconSourceId = this.host.getId();
      FabricMod.ModMenuData.DummyParentData parentData = this.host.getModMenuData().getDummyParentData();
      String iconPath = null;
      if (parentData != null) {
         iconPath = parentData.getIcon().orElse(null);
      }

      if ("inherit".equals(iconPath)) {
         return this.host.getIcon(iconHandler, i);
      }

      if (iconPath == null) {
         iconSourceId = "modmenu";
         if (this.id.equals("fabric-api")) {
            iconPath = "assets/modmenu/fabric.png";
         } else {
            iconPath = "assets/modmenu/unknown_parent.png";
         }
      }

      String finalIconSourceId = iconSourceId;
      ModContainer iconSource = (ModContainer)FabricLoader.getInstance()
         .getModContainer(iconSourceId)
         .orElseThrow(() -> new RuntimeException("Cannot get ModContainer for Fabric mod with id " + finalIconSourceId));
      return Objects.requireNonNull(
         iconHandler.createIcon(iconSource, iconPath), "Mod icon for " + this.getId() + " is null somehow (should be filled with default in this case)"
      );
   }

   @NotNull
   @Override
   public String getDescription() {
      FabricMod.ModMenuData.DummyParentData parentData = this.host.getModMenuData().getDummyParentData();
      return parentData != null ? parentData.getDescription().orElse("") : "";
   }

   @NotNull
   @Override
   public String getVersion() {
      return "";
   }

   @NotNull
   @Override
   public String getPrefixedVersion() {
      return "";
   }

   @NotNull
   @Override
   public List<String> getAuthors() {
      return new ArrayList<>();
   }

   @Override
   public ContactInformation getContact(String author) {
      return null;
   }

   @NotNull
   @Override
   public Map<String, Collection<String>> getContributors() {
      return Map.of();
   }

   @NotNull
   @Override
   public SortedMap<String, Set<String>> getCredits() {
      return new TreeMap<>();
   }

   @NotNull
   @Override
   public Set<Mod.Badge> getBadges() {
      FabricMod.ModMenuData.DummyParentData parentData = this.host.getModMenuData().getDummyParentData();
      if (parentData != null) {
         return parentData.getBadges();
      }

      HashSet<Mod.Badge> badges = new HashSet<>();
      if (this.id.equals("fabric-api")) {
         badges.add(Mod.Badge.LIBRARY);
      }

      boolean modpackChildren = true;

      for (Mod mod : ModMenu.PARENT_MAP.get(this)) {
         if (!mod.getBadges().contains(Mod.Badge.MODPACK)) {
            modpackChildren = false;
         }
      }

      if (modpackChildren) {
         badges.add(Mod.Badge.MODPACK);
      }

      return badges;
   }

   @Nullable
   @Override
   public String getWebsite() {
      return null;
   }

   @Nullable
   @Override
   public String getIssueTracker() {
      return null;
   }

   @Nullable
   @Override
   public String getSource() {
      return null;
   }

   @Nullable
   @Override
   public String getParent() {
      return null;
   }

   @NotNull
   @Override
   public Set<String> getLicense() {
      return new HashSet<>();
   }

   @NotNull
   @Override
   public Map<String, String> getLinks() {
      return new HashMap<>();
   }

   @Override
   public boolean isReal() {
      return false;
   }

   @Override
   public boolean allowsUpdateChecks() {
      return false;
   }

   @Nullable
   @Override
   public UpdateChecker getUpdateChecker() {
      return null;
   }

   @Override
   public void setUpdateChecker(@Nullable UpdateChecker updateChecker) {
   }

   @Nullable
   @Override
   public UpdateInfo getUpdateInfo() {
      return null;
   }

   @Override
   public void setUpdateInfo(@Nullable UpdateInfo updateInfo) {
   }

   @Override
   public boolean getChildHasUpdate() {
      return this.childHasUpdate;
   }

   @Override
   public void setChildHasUpdate() {
      this.childHasUpdate = true;
   }

   @Override
   public boolean isHidden() {
      return ModMenuConfig.HIDDEN_MODS.getValue().contains(this.getId());
   }
}
