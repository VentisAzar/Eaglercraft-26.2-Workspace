package net.fabricmc.fabric.impl.resource;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.fabric.impl.base.toposort.NodeSorting;
import net.fabricmc.fabric.impl.base.toposort.SortableNode;
import net.fabricmc.fabric.impl.resource.pack.BuiltinModPackSource;
import net.fabricmc.fabric.impl.resource.pack.ModNioPackResources;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.CompositePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public sealed class ResourceLoaderImpl implements ResourceLoader permits DataResourceLoaderImpl {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<PackType, ResourceLoaderImpl> IMPL_MAP = new EnumMap<>(PackType.class);
   private static final Set<ResourceLoaderImpl.BuiltinPackResourcesEntry> BUILTIN_PACK_RESOURCES = new HashSet<>();
   private static final boolean DEBUG_RELOADERS_IDENTITY_STRICT = Boolean.getBoolean("fabric.resource_loader.debug.reloaders_identity.strict");
   private static final boolean DEBUG_RELOADERS_IDENTITY = TriState.fromSystemProperty("fabric.resource_loader.debug.reloaders_identity")
      .orElse(DEBUG_RELOADERS_IDENTITY_STRICT || FabricLoader.getInstance().isDevelopmentEnvironment());
   public static final boolean DEBUG_PROFILE_RESOURCE_RELOADERS = Boolean.getBoolean("fabric.resource_loader.debug.profile_resource_reloaders");
   private static final boolean DEBUG_RELOADERS_ORDER = Boolean.getBoolean("fabric.resource_loader.debug.reloaders_order");
   private final Map<Identifier, PreparableReloadListener> addedReloaders = new LinkedHashMap<>();
   private final Set<ResourceLoaderImpl.ReloaderOrder> reloadersOrdering = new LinkedHashSet<>();
   private final PackType type;

   public static ResourceLoaderImpl get(PackType type) {
      return IMPL_MAP.computeIfAbsent(type, target -> target == PackType.SERVER_DATA ? DataResourceLoaderImpl.INSTANCE : new ResourceLoaderImpl(type));
   }

   ResourceLoaderImpl(PackType type) {
      this.type = type;
   }

   protected boolean hasResourceReloader(Identifier id) {
      return this.addedReloaders.containsKey(id);
   }

   protected final void checkUniqueResourceReloader(Identifier id) {
      if (this.hasResourceReloader(id)) {
         throw new IllegalStateException("Tried to register resource listener %s twice!".formatted(id));
      }
   }

   @Override
   public void registerReloadListener(Identifier id, PreparableReloadListener listener) {
      Objects.requireNonNull(id, "The listener identifier should not be null.");
      Objects.requireNonNull(listener, "The listener should not be null.");
      this.checkUniqueResourceReloader(id);

      for (Entry<Identifier, PreparableReloadListener> entry : this.addedReloaders.entrySet()) {
         if (entry.getValue() == listener) {
            throw new IllegalStateException("Resource listener with ID %s already in resource listener set with ID %s!".formatted(id, entry.getKey()));
         }
      }

      this.addedReloaders.put(id, listener);
   }

   @Override
   public void addListenerOrdering(Identifier firstListener, Identifier secondListener) {
      Objects.requireNonNull(firstListener, "The first listener identifier should not be null.");
      Objects.requireNonNull(secondListener, "The second listener identifier should not be null.");
      if (firstListener.equals(secondListener)) {
         throw new IllegalArgumentException("Tried to add a phase that depends on itself.");
      }

      this.reloadersOrdering.add(new ResourceLoaderImpl.ReloaderOrder(firstListener, secondListener));
   }

   private Identifier getResourceReloaderIdForSorting(PreparableReloadListener reloader) {
      if (reloader instanceof FabricResourceReloader identifiable) {
         return identifiable.fabric$getId();
      } else {
         if (DEBUG_RELOADERS_IDENTITY) {
            String message = "The resource listener at %s does not use identifiable registration making ordering support more difficult for other modders."
               .formatted(reloader.getClass().getName());
            LOGGER.warn(message);
            if (DEBUG_RELOADERS_IDENTITY_STRICT) {
               throw new IllegalStateException(message);
            }
         }

         return Identifier.fromNamespaceAndPath(
            "unknown", "private/" + reloader.getClass().getName().replace(".", "/").replace("$", "_").toLowerCase(Locale.ROOT)
         );
      }
   }

   public static List<PreparableReloadListener> sort(PackType type, List<PreparableReloadListener> listeners) {
      if (type == null) {
         return listeners;
      }

      ResourceLoaderImpl instance = get(type);
      ArrayList<PreparableReloadListener> mutable = new ArrayList<>(listeners);
      instance.sort(mutable);
      return Collections.unmodifiableList(mutable);
   }

   protected Set<Entry<Identifier, PreparableReloadListener>> collectReloadersToAdd(@Nullable SetupMarkerResourceReloader setupMarker) {
      return new LinkedHashSet<>(this.addedReloaders.entrySet());
   }

   private void sort(List<PreparableReloadListener> reloaders) {
      SetupMarkerResourceReloader setupReloader = this.extractSetupMarker(reloaders);
      Set<Entry<Identifier, PreparableReloadListener>> reloadersToAdd = this.collectReloadersToAdd(setupReloader);
      reloadersToAdd.stream().map(Entry::getValue).forEach(reloaders::remove);
      Object2ObjectOpenHashMap<Identifier, ResourceReloaderPhaseData> runtimePhases = new Object2ObjectOpenHashMap();
      Iterator<PreparableReloadListener> itPhases = reloaders.iterator();
      ResourceReloaderPhaseData last = new ResourceReloaderPhaseData(ResourceReloaderKeys.BEFORE_VANILLA, null);
      last.setVanillaStatus(ResourceReloaderPhaseData.VanillaStatus.VANILLA);
      runtimePhases.put(last.id, last);

      while (itPhases.hasNext()) {
         PreparableReloadListener currentReloader = itPhases.next();
         Identifier id = this.getResourceReloaderIdForSorting(currentReloader);
         ResourceReloaderPhaseData current = new ResourceReloaderPhaseData(id, currentReloader);
         current.setVanillaStatus(ResourceReloaderPhaseData.VanillaStatus.VANILLA);
         runtimePhases.put(id, current);
         SortableNode.link(last, current);
         last = current;
      }

      ResourceReloaderPhaseData.AfterVanilla afterVanilla = new ResourceReloaderPhaseData.AfterVanilla(ResourceReloaderKeys.AFTER_VANILLA);
      runtimePhases.put(afterVanilla.id, afterVanilla);
      SortableNode.link(last, afterVanilla);

      for (Entry<Identifier, PreparableReloadListener> moddedReloader : reloadersToAdd) {
         ResourceReloaderPhaseData phase = new ResourceReloaderPhaseData(moddedReloader.getKey(), moddedReloader.getValue());
         runtimePhases.put(phase.id, phase);
      }

      for (ResourceLoaderImpl.ReloaderOrder order : this.reloadersOrdering) {
         ResourceReloaderPhaseData first = (ResourceReloaderPhaseData)runtimePhases.get(order.first);
         if (first != null) {
            ResourceReloaderPhaseData second = (ResourceReloaderPhaseData)runtimePhases.get(order.second);
            if (second != null) {
               SortableNode.link(first, second);
            }
         }
      }

      ObjectIterator var15 = runtimePhases.values().iterator();

      while (var15.hasNext()) {
         ResourceReloaderPhaseData putAfter = (ResourceReloaderPhaseData)var15.next();
         if (putAfter != afterVanilla
            && (
               putAfter.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.NONE
                  || putAfter.vanillaStatus == ResourceReloaderPhaseData.VanillaStatus.AFTER
            )) {
            SortableNode.link(afterVanilla, putAfter);
         }
      }

      ArrayList<ResourceReloaderPhaseData> phases = new ArrayList<>(runtimePhases.values());
      NodeSorting.sort(phases, "resource reloaders", Comparator.comparing(data -> data.id));
      reloaders.clear();
      if (setupReloader != null) {
         reloaders.add(setupReloader);
      }

      for (ResourceReloaderPhaseData phase : phases) {
         if (phase.resourceReloader != null) {
            reloaders.add(phase.resourceReloader);
         }
      }

      if (DEBUG_RELOADERS_ORDER) {
         LOGGER.info("Sorted reloaders: {}", phases.stream().map(data -> {
            String str = data.id.toString();
            if (data.resourceReloader == null) {
               str = str + " (virtual)";
            }

            return str;
         }).collect(Collectors.joining(", ")));
      }
   }

   private @Nullable SetupMarkerResourceReloader extractSetupMarker(List<PreparableReloadListener> reloaders) {
      if (this.type == PackType.CLIENT_RESOURCES) {
         return null;
      }

      Iterator<PreparableReloadListener> it = reloaders.iterator();

      while (it.hasNext()) {
         if (it.next() instanceof SetupMarkerResourceReloader marker) {
            it.remove();
            return marker;
         }
      }

      throw new IllegalStateException("No SetupMarkerResourceReloader found in reloaders!");
   }

   public static boolean registerBuiltinPack(Identifier id, String subPath, ModContainer container, Component displayName, PackActivationType activationType) {
      List<Path> paths = container.getRootPaths();
      String separator = paths.getFirst().getFileSystem().getSeparator();
      subPath = subPath.replace("/", separator);
      ModNioPackResources resourcePack = ModNioPackResources.create(id.toString(), container, subPath, PackType.CLIENT_RESOURCES, activationType, false);
      ModNioPackResources dataPack = ModNioPackResources.create(id.toString(), container, subPath, PackType.SERVER_DATA, activationType, false);
      if (resourcePack == null && dataPack == null) {
         return false;
      }

      if (resourcePack != null) {
         BUILTIN_PACK_RESOURCES.add(new ResourceLoaderImpl.BuiltinPackResourcesEntry(displayName, resourcePack));
      }

      if (dataPack != null) {
         BUILTIN_PACK_RESOURCES.add(new ResourceLoaderImpl.BuiltinPackResourcesEntry(displayName, dataPack));
      }

      return true;
   }

   public static boolean registerBuiltinPack(Identifier id, String subPath, ModContainer container, PackActivationType activationType) {
      return registerBuiltinPack(id, subPath, container, Component.literal(id.getNamespace() + "/" + id.getPath()), activationType);
   }

   public static void registerBuiltinResourcePacks(PackType type, Consumer<Pack> consumer) {
      for (ResourceLoaderImpl.BuiltinPackResourcesEntry entry : BUILTIN_PACK_RESOURCES) {
         final ModNioPackResources pack = entry.packResources();
         if (!pack.getNamespaces(type).isEmpty()) {
            PackLocationInfo info = new PackLocationInfo(
               pack.packId(), entry.displayName(), new BuiltinModPackSource(pack.getFabricModMetadata().getName()), pack.knownPackInfo()
            );
            PackSelectionConfig selectionInfo = new PackSelectionConfig(pack.getActivationType() == PackActivationType.ALWAYS_ENABLED, Position.TOP, false);
            Pack profile = Pack.readMetaAndCreate(info, new ResourcesSupplier() {
               public PackResources openPrimary(PackLocationInfo location) {
                  return pack;
               }

               public PackResources openFull(PackLocationInfo location, Metadata metadata) {
                  if (metadata.overlays().isEmpty()) {
                     return pack;
                  }

                  List<PackResources> overlays = new ArrayList<>(metadata.overlays().size());

                  for (String overlay : metadata.overlays()) {
                     overlays.add(pack.createOverlay(overlay));
                  }

                  return new CompositePackResources(pack, overlays);
               }
            }, type, selectionInfo);
            consumer.accept(profile);
         }
      }
   }

   private record BuiltinPackResourcesEntry(Component displayName, ModNioPackResources packResources) {
   }

   private record ReloaderOrder(Identifier first, Identifier second) {
   }
}
