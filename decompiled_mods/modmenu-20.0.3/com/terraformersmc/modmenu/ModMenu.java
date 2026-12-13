package com.terraformersmc.modmenu;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.Multimaps;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.config.ModMenuConfigManager;
import com.terraformersmc.modmenu.event.ModMenuEventHandler;
import com.terraformersmc.modmenu.util.EnumToLowerCaseJsonConverter;
import com.terraformersmc.modmenu.util.ModMenuScreenTexts;
import com.terraformersmc.modmenu.util.NullScreenFactory;
import com.terraformersmc.modmenu.util.UpdateCheckerUtil;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.fabric.FabricDummyParentMod;
import com.terraformersmc.modmenu.util.mod.fabric.FabricMod;
import com.terraformersmc.modmenu.util.mod.quilt.QuiltMod;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModMenu implements ClientModInitializer {
   public static final String MOD_ID = "modmenu";
   public static final String GITHUB_REF = "TerraformersMC/ModMenu";
   public static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu");
   public static final Gson GSON;
   public static final Gson GSON_MINIFIED;
   public static final Map<String, Mod> MODS = new ConcurrentHashMap<>();
   public static final Map<String, Mod> ROOT_MODS = new ConcurrentHashMap<>();
   public static final ListMultimap<Mod, Mod> PARENT_MAP = Multimaps.synchronizedListMultimap(LinkedListMultimap.create());
   private static final Map<String, ConfigScreenFactory<?>> configScreenFactories = new ConcurrentHashMap<>();
   private static final List<ModMenuApi> apiImplementations = new ArrayList<>();
   private static int cachedDisplayedModCount = -1;
   public static final boolean RUNNING_QUILT = FabricLoader.getInstance().isModLoaded("quilt_loader");
   public static final boolean DEV_ENVIRONMENT = FabricLoader.getInstance().isDevelopmentEnvironment();
   public static final boolean TEXT_PLACEHOLDER_COMPAT = FabricLoader.getInstance().isModLoaded("placeholder-api");

   public static boolean hasConfigScreen(String modId) {
      return getConfigScreenFactory(modId) != null;
   }

   @Nullable
   public static Screen getConfigScreen(String modId, Screen parent) {
      ConfigScreenFactory<?> factory = getConfigScreenFactory(modId);
      return factory != null ? factory.create(parent) : null;
   }

   @Nullable
   private static ConfigScreenFactory<?> getConfigScreenFactory(String modId) {
      if (ModMenuConfig.HIDDEN_CONFIGS.getValue().contains(modId)) {
         return null;
      }

      for (ModMenuApi api : apiImplementations) {
         Map<String, ConfigScreenFactory<?>> factoryProviders = api.getProvidedConfigScreenFactories();
         if (!factoryProviders.isEmpty()) {
            factoryProviders.forEach(configScreenFactories::putIfAbsent);
         }
      }

      return configScreenFactories.get(modId);
   }

   public void onInitializeClient() {
      ModMenuConfigManager.initializeConfig();
      Set<String> modpackMods = new HashSet<>();
      Map<String, UpdateChecker> updateCheckers = new HashMap<>();
      Map<String, UpdateChecker> providedUpdateCheckers = new HashMap<>();
      FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class).forEach(entrypoint -> {
         ModMetadata metadata = entrypoint.getProvider().getMetadata();
         String modId = metadata.getId();

         try {
            ModMenuApi api = (ModMenuApi)entrypoint.getEntrypoint();
            ConfigScreenFactory<?> factory = api.getModConfigScreenFactory();
            if (!(factory instanceof NullScreenFactory)) {
               configScreenFactories.put(modId, factory);
            }

            apiImplementations.add(api);
            updateCheckers.put(modId, api.getUpdateChecker());
            providedUpdateCheckers.putAll(api.getProvidedUpdateCheckers());
            api.attachModpackBadges(modpackMods::add);
         } catch (Throwable e) {
            LOGGER.error("Mod {} provides a broken implementation of ModMenuApi", modId, e);
         }
      });

      for (ModContainer modContainer : FabricLoader.getInstance().getAllMods()) {
         Mod mod;
         if (RUNNING_QUILT) {
            mod = new QuiltMod(modContainer, modpackMods);
         } else {
            mod = new FabricMod(modContainer, modpackMods);
         }

         UpdateChecker updateChecker = updateCheckers.get(mod.getId());
         if (updateChecker == null) {
            updateChecker = providedUpdateCheckers.get(mod.getId());
         }

         MODS.put(mod.getId(), mod);
         mod.setUpdateChecker(updateChecker);
      }

      checkForUpdates();
      Map<String, Mod> dummyParents = new HashMap<>();
      HashSet<String> modParentSet = new HashSet<>();

      for (Mod mod : MODS.values()) {
         String parentId = mod.getParent();
         if (parentId == null) {
            ROOT_MODS.put(mod.getId(), mod);
         } else {
            modParentSet.clear();

            while (true) {
               Mod parent = MODS.getOrDefault(parentId, dummyParents.get(parentId));
               if (parent == null && mod instanceof FabricMod) {
                  parent = new FabricDummyParentMod((FabricMod)mod, parentId);
                  dummyParents.put(parentId, parent);
               }

               parentId = parent != null ? parent.getParent() : null;
               if (parentId != null) {
                  if (!modParentSet.contains(parentId)) {
                     modParentSet.add(parentId);
                     continue;
                  }

                  LOGGER.warn("Mods contain each other as parents: {}", modParentSet);
                  parent = null;
               }

               if (parent == null) {
                  ROOT_MODS.put(mod.getId(), mod);
               } else {
                  PARENT_MAP.put(parent, mod);
               }
               break;
            }
         }
      }

      MODS.putAll(dummyParents);
      ModMenuEventHandler.register();
   }

   public static void clearModCountCache() {
      cachedDisplayedModCount = -1;
   }

   public static void checkForUpdates() {
      UpdateCheckerUtil.checkForUpdates();
   }

   public static boolean areModUpdatesAvailable() {
      if (!ModMenuConfig.UPDATE_CHECKER.getValue()) {
         return false;
      }

      for (Mod mod : MODS.values()) {
         if (!mod.isHidden()
            && !ModMenuConfig.SHOW_LIBRARIES.getValue().hideMod(mod, getConfigScreenFactory(mod.getId()) != null)
            && (mod.hasUpdate() || mod.getChildHasUpdate())) {
            return true;
         }
      }

      return false;
   }

   public static String getDisplayedModCount() {
      if (cachedDisplayedModCount == -1) {
         boolean includeChildren = ModMenuConfig.COUNT_CHILDREN.getValue();
         boolean includeLibraries = ModMenuConfig.COUNT_LIBRARIES.getValue();
         boolean includeHidden = ModMenuConfig.COUNT_HIDDEN_MODS.getValue();
         cachedDisplayedModCount = Math.toIntExact(MODS.values().stream().filter(mod -> {
            boolean isChild = mod.getParent() != null;
            if (!includeChildren && isChild) {
               return false;
            }

            boolean isLibrary = mod.getBadges().contains(Mod.Badge.LIBRARY);
            return !includeLibraries && isLibrary ? false : includeHidden || !mod.isHidden();
         }).count());
      }

      return NumberFormat.getInstance().format(cachedDisplayedModCount);
   }

   public static Component createModsButtonText(boolean title) {
      ModMenuConfig.TitleMenuButtonStyle titleStyle = ModMenuConfig.MODS_BUTTON_STYLE.getValue();
      ModMenuConfig.GameMenuButtonStyle gameMenuStyle = ModMenuConfig.GAME_MENU_BUTTON_STYLE.getValue();
      boolean isIcon = title ? titleStyle == ModMenuConfig.TitleMenuButtonStyle.ICON : gameMenuStyle == ModMenuConfig.GameMenuButtonStyle.ICON;
      boolean isShort = title ? titleStyle == ModMenuConfig.TitleMenuButtonStyle.SHRINK : gameMenuStyle == ModMenuConfig.GameMenuButtonStyle.ICON;
      MutableComponent modsText = ModMenuScreenTexts.TITLE.copy();
      if (ModMenuConfig.MOD_COUNT_LOCATION.getValue().isOnModsButton() && !isIcon) {
         String count = getDisplayedModCount();
         if (isShort) {
            modsText.append(Component.literal(" ")).append(Component.translatable("modmenu.loaded.short", new Object[]{count}));
         } else {
            String specificKey = "modmenu.loaded." + count;
            String key = Language.getInstance().has(specificKey) ? specificKey : "modmenu.loaded";
            if (ModMenuConfig.EASTER_EGGS.getValue() && Language.getInstance().has(specificKey + ".secret")) {
               key = specificKey + ".secret";
            }

            modsText.append(Component.literal(" ")).append(Component.translatable(key, new Object[]{count}));
         }
      }

      return modsText;
   }

   static {
      GsonBuilder builder = new GsonBuilder()
         .registerTypeHierarchyAdapter(Enum.class, new EnumToLowerCaseJsonConverter())
         .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES);
      GSON = builder.setPrettyPrinting().create();
      GSON_MINIFIED = builder.create();
   }
}
