package de.cristelknight.cristellib.builtinpacks;

import com.mojang.datafixers.util.Pair;
import de.cristelknight.cristellib.Constants;
import de.cristelknight.cristellib.config.simple.ConfigRegistry;
import de.cristelknight.cristellib.platform.Services;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.CompositePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class BuiltInPackLoader {
   private static final Object PACK_LOCK = new Object();
   private static final List<BuiltInPack> REGISTERED_PACKS = new ArrayList<>();
   private static List<BuiltInPack> frozenPacks = List.of();
   private static boolean frozen;

   public static void registerAlwaysOnPack(Identifier path, Component displayName) {
      registerPack(path, displayName, () -> true);
   }

   public static void registerPack(Identifier path, Component displayName, Supplier<Boolean> supplier) {
      Pair<PackResources, PackResources> packs = Services.PLATFORM.registerBuiltinResourcePack(path, displayName);
      if (packs != null) {
         PackResources server = (PackResources)packs.getFirst();
         PackResources client = (PackResources)packs.getSecond();
         if (server != null) {
            registerPack(server, displayName, supplier, PackType.SERVER_DATA);
         }

         if (client != null) {
            registerPack(client, displayName, supplier, PackType.CLIENT_RESOURCES);
         }
      }
   }

   public static void registerPack(PackResources packResource, Component displayName, Supplier<Boolean> supplier, PackType type) {
      synchronized (PACK_LOCK) {
         if (frozen) {
            throw new IllegalStateException(
               Constants.getWithPrefix(String.format("BuiltInPack Registry is already frozen. Cannot add Pack with id: %s", packResource.packId()))
            );
         }

         REGISTERED_PACKS.add(new BuiltInPack(packResource, displayName, supplier, type));
      }
   }

   public static List<String> getCustomIDs() {
      return getFrozenPacks().stream().map(pack -> pack.packResource().packId()).filter(id -> !id.equals(Constants.CRISTEL_LIB_PACK_ID.toString())).toList();
   }

   public static void getPacks(Consumer<Pack> consumer, PackType type) {
      List<BuiltInPack> packs = getFrozenPacks();
      if (!packs.isEmpty()) {
         BuiltInPackConfig config = ConfigRegistry.get(BuiltInPackConfig.class);

         for (BuiltInPack entry : packs) {
            PackResources pack = entry.packResource();
            if (entry.type().equals(type) && !pack.getNamespaces(type).isEmpty() && entry.supplier().get() && !config.disabledPacks().contains(pack.packId())) {
               Pack profile = buildPack(entry, type);
               if (profile != null) {
                  consumer.accept(profile);
               }
            }
         }
      }
   }

   public static void registerEachPackAsSource(PackType type, Consumer<RepositorySource> sourceRegistrar) {
      List<BuiltInPack> packs = getFrozenPacks();
      if (!packs.isEmpty()) {
         for (BuiltInPack entry : packs) {
            PackResources pack = entry.packResource();
            if (entry.type().equals(type) && !pack.getNamespaces(type).isEmpty()) {
               sourceRegistrar.accept(consumer -> {
                  BuiltInPackConfig config = ConfigRegistry.get(BuiltInPackConfig.class);
                  if (entry.supplier().get() && !config.disabledPacks().contains(pack.packId())) {
                     Pack profile = buildPack(entry, type);
                     if (profile != null) {
                        consumer.accept(profile);
                     }
                  }
               });
            }
         }
      }
   }

   @Nullable
   private static Pack buildPack(BuiltInPack entry, PackType type) {
      final PackResources pack = entry.packResource();
      Component displayName = entry.displayName();
      PackLocationInfo metadata = new PackLocationInfo(pack.packId(), displayName, new BuiltinResourcePackSource(), pack.knownPackInfo());
      PackSelectionConfig selectionConfig = new PackSelectionConfig(true, Position.TOP, false);
      Pack profile = Pack.readMetaAndCreate(
         metadata,
         new ResourcesSupplier() {
            @NotNull
            public PackResources openPrimary(@NonNull PackLocationInfo var1) {
               return pack;
            }

            public @NonNull PackResources openFull(@NonNull PackLocationInfo packLocationInfo, @NonNull Metadata metadatax) {
               if (metadatax.overlays().isEmpty()) {
                  return pack;
               }

               List<PackResources> overlays = new ArrayList<>(metadatax.overlays().size());

               for (String overlay : metadatax.overlays()) {
                  PackResources overlayPack = pack instanceof OverlayPack packWithOverlays
                     ? packWithOverlays.createOverlay(overlay)
                     : Services.PLATFORM.createOverlay(pack, overlay);
                  if (overlayPack != null) {
                     overlays.add(overlayPack);
                  }
               }

               return new CompositePackResources(pack, overlays);
            }
         },
         type,
         selectionConfig
      );
      if (profile == null) {
         Constants.LOG.error("Pack Profile with display name: {} is null", displayName);
      }

      return profile;
   }

   public static void freeze() {
      synchronized (PACK_LOCK) {
         if (!frozen) {
            frozenPacks = List.copyOf(REGISTERED_PACKS);
            frozen = true;
         }
      }
   }

   private static List<BuiltInPack> getFrozenPacks() {
      synchronized (PACK_LOCK) {
         if (!frozen) {
            throw new IllegalStateException(Constants.getWithPrefix("Tried to load Packs before the Registry phase is over!"));
         } else {
            return frozenPacks;
         }
      }
   }
}
