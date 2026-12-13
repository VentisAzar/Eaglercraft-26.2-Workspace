package com.terraformersmc.modmenu.util.mod.fabric;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.VersionUtil;
import com.terraformersmc.modmenu.util.mod.Mod;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModEnvironment;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;
import net.fabricmc.loader.api.metadata.CustomValue.CvObject;
import net.fabricmc.loader.api.metadata.CustomValue.CvType;
import net.fabricmc.loader.api.metadata.ModOrigin.Kind;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FabricMod implements Mod {
   private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | FabricMod");
   protected final ModContainer container;
   protected final ModMetadata metadata;
   protected final FabricMod.ModMenuData modMenuData;
   protected final Set<Mod.Badge> badges;
   protected final Map<String, String> links = new HashMap<>();
   @Nullable
   protected UpdateChecker updateChecker = null;
   @Nullable
   protected UpdateInfo updateInfo = null;
   protected boolean defaultIconWarning = true;
   protected boolean allowsUpdateChecks = true;
   protected boolean childHasUpdate = false;

   public FabricMod(ModContainer modContainer, Set<String> modpackMods) {
      this.container = modContainer;
      this.metadata = modContainer.getMetadata();
      String id = this.metadata.getId();
      if ("minecraft".equals(id) || "java".equals(id)) {
         this.allowsUpdateChecks = false;
      }

      Optional<String> parentId = Optional.empty();
      FabricMod.ModMenuData.DummyParentData parentData = null;
      Set<String> badgeNames = new HashSet<>();
      CustomValue modMenuValue = this.metadata.getCustomValue("modmenu");
      if (modMenuValue != null && modMenuValue.getType() == CvType.OBJECT) {
         CvObject modMenuObject = modMenuValue.getAsObject();
         CustomValue parentCv = modMenuObject.get("parent");
         if (parentCv != null) {
            if (parentCv.getType() == CvType.STRING) {
               parentId = Optional.of(parentCv.getAsString());
            } else if (parentCv.getType() == CvType.OBJECT) {
               try {
                  CvObject parentObj = parentCv.getAsObject();
                  parentId = CustomValueUtil.getString("id", parentObj);
                  parentData = new FabricMod.ModMenuData.DummyParentData(
                     parentId.orElseThrow(() -> new RuntimeException("Parent object lacks an id")),
                     CustomValueUtil.getString("name", parentObj),
                     CustomValueUtil.getString("description", parentObj),
                     CustomValueUtil.getString("icon", parentObj),
                     CustomValueUtil.getStringSet("badges", parentObj).orElse(new HashSet<>())
                  );
                  if (parentId.orElse("").equals(id)) {
                     parentId = Optional.empty();
                     parentData = null;
                     throw new RuntimeException("Mod declared itself as its own parent");
                  }
               } catch (Throwable t) {
                  LOGGER.error("Error loading parent data from mod: {}", id, t);
               }
            }
         }

         badgeNames.addAll(CustomValueUtil.getStringSet("badges", modMenuObject).orElse(new HashSet<>()));
         this.links.putAll(CustomValueUtil.getStringMap("links", modMenuObject).orElse(new HashMap<>()));
         this.allowsUpdateChecks = CustomValueUtil.getBoolean("update_checker", modMenuObject).orElse(true);
      }

      boolean isGenerated = CustomValueUtil.getBoolean("fabric-loom:generated", this.metadata).orElse(false);
      if (isGenerated && parentId.isEmpty() && this.container.getContainingMod().isPresent()) {
         ModContainer inside = (ModContainer)this.container.getContainingMod().get();
         parentId = Optional.of(inside.getMetadata().getId());
      }

      this.modMenuData = new FabricMod.ModMenuData(badgeNames, parentId, parentData, id);
      if (id.startsWith("fabric") && this.metadata.containsCustomValue("fabric-api:module-lifecycle")) {
         if (!FabricLoader.getInstance().isModLoaded("fabric-api") && FabricLoader.getInstance().isModLoaded("fabric")) {
            this.modMenuData.fillParentIfEmpty("fabric");
         } else {
            this.modMenuData.fillParentIfEmpty("fabric-api");
         }

         this.modMenuData.badges.add(Mod.Badge.LIBRARY);
      }

      if (id.startsWith("fabric")
         && (
            id.equals("fabricloader")
               || this.metadata.getProvides().contains("fabricloader")
               || id.equals("fabric")
               || id.equals("fabric-api")
               || this.metadata.getProvides().contains("fabric")
               || this.metadata.getProvides().contains("fabric-api")
               || id.equals("fabric-language-kotlin")
         )) {
         this.modMenuData.badges.add(Mod.Badge.LIBRARY);
      }

      this.badges = this.modMenuData.badges;
      if (this.metadata.getEnvironment() == ModEnvironment.CLIENT) {
         this.badges.add(Mod.Badge.CLIENT);
      }

      if (isGenerated || "java".equals(id)) {
         this.badges.add(Mod.Badge.LIBRARY);
      }

      if ("deprecated".equals(CustomValueUtil.getString("fabric-api:module-lifecycle", this.metadata).orElse(null))) {
         this.badges.add(Mod.Badge.DEPRECATED);
      }

      if (this.metadata.containsCustomValue("patchwork:patcherMeta")) {
         this.badges.add(Mod.Badge.PATCHWORK_FORGE);
      }

      if (modpackMods.contains(this.getId()) && !"builtin".equals(this.metadata.getType())) {
         this.badges.add(Mod.Badge.MODPACK);
      }

      if ("minecraft".equals(this.getId())) {
         this.badges.add(Mod.Badge.MINECRAFT);
      }
   }

   @NotNull
   public ModContainer getContainer() {
      return this.container;
   }

   @NotNull
   @Override
   public String getId() {
      return this.metadata.getId();
   }

   @NotNull
   @Override
   public String getName() {
      return this.metadata.getName();
   }

   @NotNull
   @Override
   public DynamicTexture getIcon(FabricIconHandler iconHandler, int i) {
      String iconSourceId = this.getId();
      String iconPath = this.metadata.getIconPath(i).orElse("assets/" + this.getId() + "/icon.png");
      if ("minecraft".equals(this.getId())) {
         iconSourceId = "modmenu";
         iconPath = "assets/modmenu/minecraft_icon.png";
      } else if ("java".equals(this.getId())) {
         iconSourceId = "modmenu";
         iconPath = "assets/modmenu/java_icon.png";
      }

      String finalIconSourceId = iconSourceId;
      ModContainer iconSource = (ModContainer)FabricLoader.getInstance()
         .getModContainer(iconSourceId)
         .orElseThrow(() -> new RuntimeException("Cannot get ModContainer for Fabric mod with id " + finalIconSourceId));
      DynamicTexture icon = iconHandler.createIcon(iconSource, iconPath);
      if (icon == null) {
         if (this.defaultIconWarning) {
            LOGGER.warn("Warning! Mod {} has a broken icon, loading default icon", this.metadata.getId());
            this.defaultIconWarning = false;
         }

         return Objects.requireNonNull(
            iconHandler.createIcon(
               (ModContainer)FabricLoader.getInstance()
                  .getModContainer("modmenu")
                  .orElseThrow(() -> new RuntimeException("Cannot get ModContainer for Fabric mod with id modmenu")),
               "assets/modmenu/unknown_icon.png"
            )
         );
      } else {
         return icon;
      }
   }

   @NotNull
   @Override
   public String getDescription() {
      return this.metadata.getDescription();
   }

   @NotNull
   @Override
   public String getTranslatedDescription() {
      String description = Mod.super.getTranslatedDescription();
      if (this.getId().equals("java")) {
         description = description + "\n" + I18n.get("modmenu.javaDistributionName", new Object[]{this.getName()});
      }

      return description;
   }

   @NotNull
   @Override
   public String getVersion() {
      return "java".equals(this.getId()) ? System.getProperty("java.version") : this.metadata.getVersion().getFriendlyString();
   }

   @NotNull
   @Override
   public String getPrefixedVersion() {
      return VersionUtil.getPrefixedVersion(this.getVersion());
   }

   @NotNull
   @Override
   public List<String> getAuthors() {
      List<String> authors = this.metadata.getAuthors().stream().<String>map(Person::getName).collect(Collectors.toList());
      if (authors.isEmpty()) {
         if ("minecraft".equals(this.getId())) {
            return Lists.newArrayList(new String[]{"Mojang Studios"});
         }

         if ("java".equals(this.getId())) {
            return Lists.newArrayList(new String[]{System.getProperty("java.vendor")});
         }
      }

      return authors;
   }

   @Override
   public ContactInformation getContact(String author) {
      for (Person person : this.metadata.getAuthors()) {
         if (person.getName().equals(author)) {
            return person.getContact();
         }
      }

      for (Person person : this.metadata.getContributors()) {
         if (person.getName().equals(author)) {
            return person.getContact();
         }
      }

      return null;
   }

   @NotNull
   @Override
   public Map<String, Collection<String>> getContributors() {
      LinkedHashMap<String, Collection<String>> contributors = new LinkedHashMap<>();

      for (Person contributor : this.metadata.getContributors()) {
         contributors.put(contributor.getName(), List.of("Contributor"));
      }

      return contributors;
   }

   @NotNull
   @Override
   public SortedMap<String, Set<String>> getCredits() {
      SortedMap<String, Set<String>> credits = new TreeMap<>();
      List<String> authors = this.getAuthors();
      Map<String, Collection<String>> contributors = this.getContributors();

      for (String author : authors) {
         contributors.put(author, List.of("Author"));
      }

      for (Entry<String, Collection<String>> contributor : contributors.entrySet()) {
         for (String role : contributor.getValue()) {
            credits.computeIfAbsent(role, key -> new LinkedHashSet<>());
            credits.get(role).add(contributor.getKey());
         }
      }

      return credits;
   }

   @NotNull
   @Override
   public Set<Mod.Badge> getBadges() {
      return this.badges;
   }

   @Nullable
   @Override
   public String getWebsite() {
      if ("minecraft".equals(this.getId())) {
         return "https://www.minecraft.net/";
      } else {
         return "java".equals(this.getId()) ? System.getProperty("java.vendor.url") : (String)this.metadata.getContact().get("homepage").orElse(null);
      }
   }

   @Nullable
   @Override
   public String getIssueTracker() {
      return "minecraft".equals(this.getId()) ? "https://aka.ms/snapshotbugs?ref=game" : (String)this.metadata.getContact().get("issues").orElse(null);
   }

   @Nullable
   @Override
   public String getSource() {
      return (String)this.metadata.getContact().get("sources").orElse(null);
   }

   @Nullable
   @Override
   public String getParent() {
      return this.modMenuData.parent.orElse(null);
   }

   @NotNull
   @Override
   public Set<String> getLicense() {
      return "minecraft".equals(this.getId()) ? Sets.newHashSet(new String[]{"Minecraft EULA"}) : Sets.newHashSet(this.metadata.getLicense());
   }

   @NotNull
   @Override
   public Map<String, String> getLinks() {
      return this.links;
   }

   @Override
   public boolean isReal() {
      return true;
   }

   @Override
   public boolean allowsUpdateChecks() {
      return ModMenuConfig.DISABLE_UPDATE_CHECKER.getValue().contains(this.getId()) ? false : this.allowsUpdateChecks;
   }

   @Nullable
   @Override
   public UpdateChecker getUpdateChecker() {
      return this.updateChecker;
   }

   @Override
   public void setUpdateChecker(@Nullable UpdateChecker updateChecker) {
      this.updateChecker = updateChecker;
   }

   @Nullable
   @Override
   public UpdateInfo getUpdateInfo() {
      return this.updateInfo;
   }

   @Override
   public void setUpdateInfo(@Nullable UpdateInfo updateInfo) {
      this.updateInfo = updateInfo;
      String parent = this.getParent();
      if (parent != null && updateInfo != null && updateInfo.isUpdateAvailable()) {
         ModMenu.MODS.get(parent).setChildHasUpdate();
      }
   }

   public FabricMod.ModMenuData getModMenuData() {
      return this.modMenuData;
   }

   @Nullable
   @Override
   public String getSha512Hash() throws IOException {
      if (this.container.getContainingMod().isEmpty() && this.container.getOrigin().getKind() == Kind.PATH) {
         List<Path> paths = this.container.getOrigin().getPaths();
         Optional<Path> fileOptional = paths.stream().filter(path -> path.toString().toLowerCase(Locale.ROOT).endsWith(".jar")).findFirst();
         if (fileOptional.isPresent()) {
            File file = fileOptional.get().toFile();
            if (file.isFile()) {
               return Files.asByteSource(file).hash(Hashing.sha512()).toString();
            }
         }
      }

      return null;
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

   static class ModMenuData {
      private final Set<Mod.Badge> badges;
      private Optional<String> parent;
      @Nullable
      private final FabricMod.ModMenuData.DummyParentData dummyParentData;

      public ModMenuData(Set<String> badges, Optional<String> parent, FabricMod.ModMenuData.DummyParentData dummyParentData, String id) {
         this.badges = Mod.Badge.convert(badges, id);
         this.parent = parent;
         this.dummyParentData = dummyParentData;
      }

      public Set<Mod.Badge> getBadges() {
         return this.badges;
      }

      public Optional<String> getParent() {
         return this.parent;
      }

      @Nullable
      public FabricMod.ModMenuData.DummyParentData getDummyParentData() {
         return this.dummyParentData;
      }

      public void addClientBadge(boolean add) {
         if (add) {
            this.badges.add(Mod.Badge.CLIENT);
         }
      }

      public void addLibraryBadge(boolean add) {
         if (add) {
            this.badges.add(Mod.Badge.LIBRARY);
         }
      }

      public void fillParentIfEmpty(String parent) {
         if (!this.parent.isPresent()) {
            this.parent = Optional.of(parent);
         }
      }

      public static class DummyParentData {
         private final String id;
         private final Optional<String> name;
         private final Optional<String> description;
         private final Optional<String> icon;
         private final Set<Mod.Badge> badges;

         public DummyParentData(String id, Optional<String> name, Optional<String> description, Optional<String> icon, Set<String> badges) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.icon = icon;
            this.badges = Mod.Badge.convert(badges, id);
         }

         public String getId() {
            return this.id;
         }

         public Optional<String> getName() {
            return this.name;
         }

         public Optional<String> getDescription() {
            return this.description;
         }

         public Optional<String> getIcon() {
            return this.icon;
         }

         public Set<Mod.Badge> getBadges() {
            return this.badges;
         }
      }
   }
}
