package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IBiomeWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import java.io.IOException;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Direct;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public class BiomeWrapper implements IBiomeWrapper {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final ConcurrentMap<Holder<Biome>, BiomeWrapper> WRAPPER_BY_BIOME = new ConcurrentHashMap<>();
   public static final ConcurrentHashMap<String, BiomeWrapper> WRAPPER_BY_RESOURCE_LOCATION = new ConcurrentHashMap<>();
   private static final HashSet<String> BROKEN_RESOURCE_LOCATION_STRINGS = new HashSet<>();
   public static final String EMPTY_BIOME_STRING = "EMPTY";
   public static final BiomeWrapper EMPTY_WRAPPER = new BiomeWrapper(null, null);
   public static final String PLAINS_RESOURCE_LOCATION_STRING = "minecraft:plains";
   private static boolean emptyStringWarningLogged = false;
   private static boolean emptyLevelSerializeFailLogged = false;
   public final Holder<Biome> biome;
   private String serialString;
   private final int hashCode;

   public static BiomeWrapper getBiomeWrapper(Holder<Biome> biome, ILevelWrapper levelWrapper) {
      if (biome == null) {
         return EMPTY_WRAPPER;
      }

      BiomeWrapper biomeWrapper = WRAPPER_BY_BIOME.get(biome);
      if (biomeWrapper != null) {
         return biomeWrapper;
      }

      BiomeWrapper newWrapper = new BiomeWrapper(biome, levelWrapper);
      WRAPPER_BY_BIOME.put(biome, newWrapper);
      return newWrapper;
   }

   private BiomeWrapper(Holder<Biome> biome, ILevelWrapper levelWrapper) {
      this.biome = biome;
      this.serialString = this.serialize(levelWrapper);
      this.hashCode = Objects.hash(this.serialString);
   }

   @Override
   public String getName() {
      return this == EMPTY_WRAPPER ? "EMPTY" : this.biome.unwrapKey().orElse(Biomes.THE_VOID).registry().toString();
   }

   @Override
   public boolean isColdBiome() {
      return ((Biome)this.biome.value()).getBaseTemperature() < 0.1F;
   }

   @Override
   public String getSerialString() {
      return this.serialString;
   }

   @Override
   public Object getWrappedMcObject() {
      return this.biome;
   }

   public static void clearCache() {
      WRAPPER_BY_BIOME.clear();
      WRAPPER_BY_RESOURCE_LOCATION.clear();
   }

   public String serialize(ILevelWrapper levelWrapper) {
      if (this.biome == null) {
         return "EMPTY";
      }

      if (levelWrapper == null) {
         if (!emptyLevelSerializeFailLogged) {
            emptyLevelSerializeFailLogged = true;
            LOGGER.warn(
               "Unable to serialize biome: [" + this.biome + "] because the passed in level wrapper is null. Future errors of this type won't be logged."
            );
         }

         return "EMPTY";
      } else {
         Level level = (Level)levelWrapper.getWrappedMcObject();
         RegistryAccess registryAccess = level.registryAccess();
         Identifier resourceLocation = registryAccess.lookupOrThrow(Registries.BIOME).getKey((Biome)this.biome.value());
         if (resourceLocation == null) {
            String biomeName = ((Biome)this.biome.value()).toString();
            LOGGER.warn("unable to serialize: " + biomeName);
            this.serialString = "";
         } else {
            this.serialString = resourceLocation.getNamespace() + ":" + resourceLocation.getPath();
         }

         return this.serialString;
      }
   }

   public static IBiomeWrapper deserialize(String resourceLocationString, ILevelWrapper levelWrapper) throws IOException {
      String finalResourceStateString = resourceLocationString;
      if (resourceLocationString.equals("EMPTY")) {
         if (!emptyStringWarningLogged) {
            emptyStringWarningLogged = true;
            LOGGER.warn(
               "[EMPTY] biome string deserialized. This may mean the level was null when a save was attempted, a file saving error, or a biome saving error. Future errors will not be logged."
            );
         }

         return EMPTY_WRAPPER;
      } else {
         if (resourceLocationString.trim().isEmpty() || resourceLocationString.equals("")) {
            LOGGER.warn("Null biome string deserialized.");
            return EMPTY_WRAPPER;
         }

         if (WRAPPER_BY_RESOURCE_LOCATION.containsKey(finalResourceStateString)) {
            return WRAPPER_BY_RESOURCE_LOCATION.get(finalResourceStateString);
         }

         BiomeWrapper foundWrapper = EMPTY_WRAPPER;

         try {
            Level level = (Level)levelWrapper.getWrappedMcObject();
            RegistryAccess registryAccess = level.registryAccess();
            BiomeWrapper.BiomeDeserializeResult deserializeResult = deserializeBiome(resourceLocationString, registryAccess);
            if (!deserializeResult.success) {
               if (!BROKEN_RESOURCE_LOCATION_STRINGS.contains(resourceLocationString)) {
                  BROKEN_RESOURCE_LOCATION_STRINGS.add(resourceLocationString);
                  LOGGER.warn("Unable to deserialize biome from string: [" + resourceLocationString + "]");
               }

               return EMPTY_WRAPPER;
            } else {
               return getBiomeWrapper(deserializeResult.biome, levelWrapper);
            }
         } catch (Exception e) {
            throw new IOException("Failed to deserialize the string [" + finalResourceStateString + "] into a BiomeWrapper: " + e.getMessage(), e);
         } finally {
            WRAPPER_BY_RESOURCE_LOCATION.putIfAbsent(finalResourceStateString, foundWrapper);
         }
      }
   }

   public static BiomeWrapper.BiomeDeserializeResult deserializeBiome(String resourceLocationString, RegistryAccess registryAccess) throws IOException {
      int separatorIndex = resourceLocationString.indexOf(":");
      if (separatorIndex == -1) {
         throw new IOException("Unable to parse resource location string: [" + resourceLocationString + "].");
      }

      Identifier resourceLocation;
      try {
         resourceLocation = Identifier.fromNamespaceAndPath(
            resourceLocationString.substring(0, separatorIndex), resourceLocationString.substring(separatorIndex + 1)
         );
      } catch (Exception e) {
         throw new IOException("No Resource Location found for the string: [" + resourceLocationString + "] Error: [" + e.getMessage() + "].");
      }

      Optional<Reference<Biome>> optionalBiomeHolder = registryAccess.lookupOrThrow(Registries.BIOME).get(resourceLocation);
      boolean success;
      Holder<Biome> biome;
      if (optionalBiomeHolder.isPresent()) {
         Biome unwrappedBiome = (Biome)optionalBiomeHolder.get().value();
         success = unwrappedBiome != null;
         biome = new Direct(unwrappedBiome, DataComponentMap.EMPTY);
      } else {
         success = false;
         biome = null;
      }

      return new BiomeWrapper.BiomeDeserializeResult(success, biome);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         BiomeWrapper that = (BiomeWrapper)obj;
         return Objects.equals(this.getSerialString(), that.getSerialString());
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.hashCode;
   }

   @Override
   public String toString() {
      return this.getSerialString();
   }

   public static class BiomeDeserializeResult {
      public final boolean success;
      public final Holder<Biome> biome;

      public BiomeDeserializeResult(boolean success, Holder<Biome> biome) {
         this.success = success;
         this.biome = biome;
      }
   }
}
