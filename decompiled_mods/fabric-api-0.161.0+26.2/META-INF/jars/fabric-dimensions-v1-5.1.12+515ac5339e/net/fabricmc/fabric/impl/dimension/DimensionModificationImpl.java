package net.fabricmc.fabric.impl.dimension;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.dimension.v1.DimensionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.mixin.dimension.DimensionTypeAccessor;
import net.fabricmc.fabric.mixin.dimension.MappedRegistryAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributeMap.Builder;
import net.minecraft.world.level.dimension.DimensionType;

public class DimensionModificationImpl implements ModInitializer {
   public void onInitialize() {
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> finalizeWorldGen(server.registryAccess()));
   }

   public static void finalizeWorldGen(RegistryAccess registries) {
      DimensionModificationMarker modificationTracker = (DimensionModificationMarker)registries;
      modificationTracker.fabric_markDimensionsModified();
      Registry<DimensionType> dimensions = registries.lookupOrThrow(Registries.DIMENSION_TYPE);

      for (ResourceKey<DimensionType> key : dimensions.entrySet()
         .stream()
         .map(Entry::getKey)
         .sorted(Comparator.comparingInt(keyx -> dimensions.getId((DimensionType)dimensions.getValueOrThrow(keyx))))
         .toList()) {
         Reference<DimensionType> reference = dimensions.getOrThrow(key);
         if (applyChanges(reference, registries) && dimensions instanceof MappedRegistry<DimensionType> registry) {
            Map<ResourceKey<DimensionType>, RegistrationInfo> registrationInfos = ((MappedRegistryAccessor)registry).fabric_getRegistrationInfos();
            RegistrationInfo info = registrationInfos.get(key);
            RegistrationInfo newInfo = new RegistrationInfo(Optional.empty(), info.lifecycle());
            registrationInfos.put(key, newInfo);
         }
      }
   }

   private static boolean applyChanges(Holder<DimensionType> dimension, RegistryAccess registries) {
      EnvironmentAttributeMap oldAttributes = ((DimensionType)dimension.value()).attributes();
      Builder attributeBuilder = EnvironmentAttributeMap.builder().putAll(oldAttributes);
      ((DimensionEvents.ModifyAttributes)DimensionEvents.MODIFY_ATTRIBUTES.invoker()).modifyDimensionAttributes(dimension, attributeBuilder, registries);
      EnvironmentAttributeMap newAttributes = attributeBuilder.build();
      boolean changed = !oldAttributes.equals(newAttributes);
      if (changed) {
         ((DimensionTypeAccessor)dimension.value()).fabric_setAttributes(newAttributes);
      }

      return changed;
   }
}
