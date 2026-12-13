package net.fabricmc.fabric.impl.resource.pack;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.resource.v1.pack.ModPackResources;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.CustomValue.CvObject;
import net.fabricmc.loader.api.metadata.CustomValue.CvType;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.apache.commons.io.IOUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModPackResourcesUtil {
   public static final Gson GSON = new Gson();
   private static final Logger LOGGER = LoggerFactory.getLogger(ModPackResourcesUtil.class);
   private static final String LOAD_ORDER_KEY = "fabric:resource_load_order";

   private ModPackResourcesUtil() {
   }

   public static List<ModPackResources> getModResourcePacks(FabricLoader fabricLoader, PackType type, @Nullable String subPath) {
      ModPackResourcesSorter sorter = new ModPackResourcesSorter();
      Collection<ModContainer> containers = fabricLoader.getAllMods();
      List<String> allIds = containers.stream().map(ModContainer::getMetadata).<String>map(ModMetadata::getId).toList();

      for (ModContainer container : containers) {
         ModMetadata metadata = container.getMetadata();
         String id = metadata.getId();
         if (!metadata.getType().equals("builtin")) {
            ModPackResources pack = ModNioPackResources.create(id, container, subPath, type, PackActivationType.ALWAYS_ENABLED, true);
            if (pack != null) {
               sorter.addPack(pack);
               CustomValue loadOrder = metadata.getCustomValue("fabric:resource_load_order");
               if (loadOrder != null) {
                  if (loadOrder.getType() == CvType.OBJECT) {
                     CvObject object = loadOrder.getAsObject();
                     addLoadOrdering(object, allIds, sorter, ModPackResourcesUtil.Order.BEFORE, id);
                     addLoadOrdering(object, allIds, sorter, ModPackResourcesUtil.Order.AFTER, id);
                  } else {
                     LOGGER.error("[Fabric] Resource load order should be an object");
                  }
               }
            }
         }
      }

      return sorter.getPacks();
   }

   public static void addLoadOrdering(CvObject object, List<String> allIds, ModPackResourcesSorter sorter, ModPackResourcesUtil.Order order, String currentId) {
      ArrayList<String> modIds = new ArrayList<>();
      CustomValue array = object.get(order.jsonKey);
      if (array != null) {
         switch (array.getType()) {
            case STRING:
               modIds.add(array.getAsString());
               break;
            case ARRAY:
               for (CustomValue id : array.getAsArray()) {
                  if (id.getType() == CvType.STRING) {
                     modIds.add(id.getAsString());
                  }
               }
               break;
            default:
               LOGGER.error("[Fabric] {} should be a string or an array", order.jsonKey);
               return;
         }

         modIds.stream().filter(allIds::contains).forEach(modId -> sorter.addLoadOrdering(modId, currentId, order));
      }
   }

   public static void refreshAutoEnabledPacks(List<Pack> enabledProfiles, Map<String, Pack> allProfiles) {
      LOGGER.debug("[Fabric] Starting internal pack sorting with: {}", enabledProfiles.stream().map(Pack::getId).toList());
      enabledProfiles.removeIf(profilex -> ((FabricPack)profilex).fabric$isHidden());
      LOGGER.debug("[Fabric] Removed all internal packs, result: {}", enabledProfiles.stream().map(Pack::getId).toList());
      ListIterator<Pack> it = enabledProfiles.listIterator();
      Set<String> seen = new LinkedHashSet<>();

      while (it.hasNext()) {
         Pack profile = it.next();
         seen.add(profile.getId());

         for (Pack p : allProfiles.values()) {
            FabricPack fp = (FabricPack)p;
            if (fp.fabric$isHidden() && fp.fabric$parentsEnabled(seen) && seen.add(p.getId())) {
               it.add(p);
               LOGGER.debug("[Fabric] cur @ {}, auto-enabled {}, currently enabled: {}", new Object[]{profile.getId(), p.getId(), seen});
            }
         }
      }

      LOGGER.debug("[Fabric] Final sorting result: {}", enabledProfiles.stream().map(Pack::getId).toList());
   }

   public static boolean containsDefault(String filename, boolean modBundled) {
      return "pack.mcmeta".equals(filename) || modBundled && "pack.png".equals(filename);
   }

   public static InputStream getDefaultIcon() throws IOException {
      Optional<Path> loaderIconPath = FabricLoader.getInstance()
         .getModContainer("fabric-resource-loader-v1")
         .flatMap(resourceLoaderContainer -> resourceLoaderContainer.getMetadata().getIconPath(512).flatMap(resourceLoaderContainer::findPath));
      return loaderIconPath.isPresent() ? Files.newInputStream(loaderIconPath.get()) : null;
   }

   public static InputStream openDefault(ModContainer container, PackType type, String filename) throws IOException {
      switch (filename) {
         case "pack.mcmeta":
            String description = Objects.requireNonNullElse(container.getMetadata().getId(), "");
            String metadata = serializeMetadata(SharedConstants.getCurrentVersion().packVersion(type), description, type);
            return IOUtils.toInputStream(metadata, StandardCharsets.UTF_8);
         case "pack.png":
            Optional<Path> path = container.getMetadata().getIconPath(512).flatMap(container::findPath);
            if (path.isPresent()) {
               return Files.newInputStream(path.get());
            }

            return getDefaultIcon();
         default:
            return null;
      }
   }

   public static PackMetadataSection getMetadataPack(PackFormat packFormat, Component description) {
      return new PackMetadataSection(description, new InclusiveRange(packFormat));
   }

   public static JsonObject getMetadataPackJson(PackFormat packFormat, Component description, PackType type) {
      return ((JsonElement)PackMetadataSection.codecForPackType(type).encodeStart(JsonOps.INSTANCE, getMetadataPack(packFormat, description)).getOrThrow())
         .getAsJsonObject();
   }

   public static String serializeMetadata(PackFormat packFormat, String description, PackType type) {
      JsonObject pack = getMetadataPackJson(packFormat, Component.literal(description), type);
      JsonObject metadata = new JsonObject();
      metadata.add("pack", pack);
      return GSON.toJson(metadata);
   }

   public static Component getName(ModMetadata info) {
      return info.getId() != null ? Component.literal(info.getId()) : Component.translatable("pack.name.fabricMod", new Object[]{info.getId()});
   }

   public static WorldDataConfiguration createDefaultDataConfiguration() {
      ModResourcePackCreator modResourcePackCreator = new ModResourcePackCreator(PackType.SERVER_DATA);
      ArrayList<Pack> moddedResourcePacks = new ArrayList<>();
      modResourcePackCreator.loadPacks(moddedResourcePacks::add);
      ArrayList<String> enabled = new ArrayList<>(DataPackConfig.DEFAULT.getEnabled());
      ArrayList<String> disabled = new ArrayList<>(DataPackConfig.DEFAULT.getDisabled());

      for (Pack profile : moddedResourcePacks) {
         if (profile.getPackSource() == ModResourcePackCreator.RESOURCE_PACK_SOURCE) {
            enabled.add(profile.getId());
         } else {
            PackResources pack = profile.open();

            try {
               if (pack instanceof ModNioPackResources nioPack && nioPack.getActivationType().isEnabledByDefault()) {
                  enabled.add(profile.getId());
               } else {
                  disabled.add(profile.getId());
               }
            } catch (Throwable var10) {
               if (pack != null) {
                  try {
                     pack.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (pack != null) {
               pack.close();
            }
         }
      }

      return new WorldDataConfiguration(new DataPackConfig(enabled, disabled), FeatureFlags.DEFAULT_FLAGS);
   }

   public static DataPackConfig createTestServerSettings(List<String> enabled, List<String> disabled) {
      HashSet<String> moddedProfiles = new HashSet<>();
      ModResourcePackCreator modResourcePackCreator = new ModResourcePackCreator(PackType.SERVER_DATA);
      modResourcePackCreator.loadPacks(profilex -> moddedProfiles.add(profilex.getId()));
      ArrayList<String> moveToTheEnd = new ArrayList<>();
      Iterator<String> it = enabled.iterator();

      while (it.hasNext()) {
         String profile = it.next();
         if (moddedProfiles.contains(profile)) {
            moveToTheEnd.add(profile);
            it.remove();
         }
      }

      enabled.addAll(moveToTheEnd);
      return new DataPackConfig(enabled, disabled);
   }

   public static PackRepository createModdedRepository() {
      return new PackRepository(
         new RepositorySource[]{new ServerPacksSource(new DirectoryValidator(path -> true)), new ModResourcePackCreator(PackType.SERVER_DATA, true)}
      );
   }

   public enum Order {
      BEFORE("before"),
      AFTER("after");

      private final String jsonKey;

      Order(String jsonKey) {
         this.jsonKey = jsonKey;
      }
   }
}
