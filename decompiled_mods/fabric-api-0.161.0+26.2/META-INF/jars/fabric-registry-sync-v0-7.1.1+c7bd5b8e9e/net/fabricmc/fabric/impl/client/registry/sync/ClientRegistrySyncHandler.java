package net.fabricmc.fabric.impl.client.registry.sync;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletionException;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.Context;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.impl.registry.sync.RegistrySyncManager;
import net.fabricmc.fabric.impl.registry.sync.RemapException;
import net.fabricmc.fabric.impl.registry.sync.RemappableRegistry;
import net.fabricmc.fabric.impl.registry.sync.SyncCompletePayload;
import net.fabricmc.fabric.impl.registry.sync.packet.RegistrySyncPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.VisibleForTesting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientRegistrySyncHandler {
   private static final Logger LOGGER = LoggerFactory.getLogger(ClientRegistrySyncHandler.class);

   private ClientRegistrySyncHandler() {
   }

   public static void receivePacket(RegistrySyncPayload payload, Context context) {
      if (!RegistrySyncManager.DEBUG && context.client().isLocalServer()) {
         context.responseSender().sendPacket(SyncCompletePayload.INSTANCE);
      } else {
         context.client().execute(() -> {
            try {
               apply(payload);
               context.responseSender().sendPacket(SyncCompletePayload.INSTANCE);
            } catch (Throwable e) {
               LOGGER.error("Registry remapping failed!", e);
               context.responseSender().disconnect(getComponent(e));
            }
         });
      }
   }

   @VisibleForTesting
   public static void apply(RegistrySyncPayload data) throws RemapException {
      checkRemoteRemap(data);

      for (Entry<Identifier, Object2IntMap<Identifier>> entry : data.registryMap().entrySet()) {
         Identifier registryId = entry.getKey();
         Registry<?> registry = (Registry<?>)BuiltInRegistries.REGISTRY.getValue(registryId);
         if (registry == null && isRegistryOptional(registryId, data)) {
            LOGGER.info("Received registry data for unknown optional registry: {}", registryId);
         } else {
            if (!(registry instanceof RemappableRegistry remappableRegistry)) {
               throw new RemapException("Registry " + registryId + " is not remappable");
            }

            remappableRegistry.remap(entry.getValue(), RemappableRegistry.RemapMode.REMOTE);
         }
      }
   }

   @VisibleForTesting
   public static void checkRemoteRemap(RegistrySyncPayload data) throws RemapException {
      Map<Identifier, Object2IntMap<Identifier>> map = data.registryMap();
      ArrayList<Identifier> missingRegistries = new ArrayList<>();
      Map<Identifier, List<Identifier>> missingEntries = new HashMap<>();

      for (Identifier registryId : map.keySet()) {
         Object2IntMap<Identifier> remoteRegistry = map.get(registryId);
         Registry<?> registry = (Registry<?>)BuiltInRegistries.REGISTRY.getValue(registryId);
         if (registry != null) {
            ObjectIterator var8 = remoteRegistry.keySet().iterator();

            while (var8.hasNext()) {
               Identifier remoteId = (Identifier)var8.next();
               if (!registry.containsKey(remoteId)) {
                  missingEntries.computeIfAbsent(registryId, i -> new ArrayList<>()).add(remoteId);
               }
            }
         } else if (!isRegistryOptional(registryId, data)) {
            missingRegistries.add(registryId);
         }
      }

      if (!missingRegistries.isEmpty() || !missingEntries.isEmpty()) {
         if (!missingRegistries.isEmpty()) {
            LOGGER.error("Received unknown remote registries from server");

            for (Identifier registryId : missingRegistries) {
               LOGGER.error("Received unknown remote registry ({}) from server", registryId);
            }
         }

         if (!missingEntries.isEmpty()) {
            LOGGER.error("Received unknown remote registry entries from server");

            for (Entry<Identifier, List<Identifier>> entry : missingEntries.entrySet()) {
               for (Identifier identifier : entry.getValue()) {
                  LOGGER.error("Registry entry ({}) is missing from local registry ({})", identifier, entry.getKey());
               }
            }
         }

         if (!missingRegistries.isEmpty()) {
            throw new RemapException(missingRegistriesError(missingRegistries));
         } else {
            throw new RemapException(missingEntriesError(missingEntries));
         }
      }
   }

   private static Component missingRegistriesError(List<Identifier> missingRegistries) {
      MutableComponent component = Component.empty();
      int count = missingRegistries.size();
      if (count == 1) {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-registry.title.singular"));
      } else {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-registry.title.plural", new Object[]{count}));
      }

      component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-registry.subtitle.1").withStyle(ChatFormatting.GREEN));
      component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-registry.subtitle.2"));
      int toDisplay = 4;

      for (int i = 0; i < Math.min(missingRegistries.size(), 4); i++) {
         component = component.append(Component.literal(missingRegistries.get(i).toString()).withStyle(ChatFormatting.YELLOW));
         component = component.append(CommonComponents.NEW_LINE);
      }

      if (missingRegistries.size() > 4) {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-registry.footer", new Object[]{missingRegistries.size() - 4}));
      }

      return component;
   }

   private static Component missingEntriesError(Map<Identifier, List<Identifier>> missingEntries) {
      MutableComponent component = Component.empty();
      int count = missingEntries.values().stream().mapToInt(List::size).sum();
      if (count == 1) {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-remote.title.singular"));
      } else {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-remote.title.plural", new Object[]{count}));
      }

      component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-remote.subtitle.1").withStyle(ChatFormatting.GREEN));
      component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-remote.subtitle.2"));
      int toDisplay = 4;
      List<String> namespaces = missingEntries.values().stream().flatMap(Collection::stream).<String>map(Identifier::getNamespace).distinct().sorted().toList();

      for (int i = 0; i < Math.min(namespaces.size(), 4); i++) {
         component = component.append(Component.literal(namespaces.get(i)).withStyle(ChatFormatting.YELLOW));
         component = component.append(CommonComponents.NEW_LINE);
      }

      if (namespaces.size() > 4) {
         component = component.append(Component.translatable("fabric-registry-sync-v0.unknown-remote.footer", new Object[]{namespaces.size() - 4}));
      }

      return component;
   }

   private static boolean isRegistryOptional(Identifier registryId, RegistrySyncPayload data) {
      EnumSet<RegistryAttribute> registryAttributes = data.registryAttributes().get(registryId);
      return registryAttributes.contains(RegistryAttribute.OPTIONAL);
   }

   private static Component getComponent(Throwable e) {
      if (e instanceof RemapException remapException) {
         Component component = remapException.getComponent();
         if (component != null) {
            return component;
         }
      } else if (e instanceof CompletionException completionException) {
         return getComponent(completionException.getCause());
      }

      return Component.literal("Registry remapping failed: " + e.getMessage());
   }
}
