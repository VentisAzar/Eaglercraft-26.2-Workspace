package net.fabricmc.fabric.impl.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.RegistrySetBuilder.RegistryBootstrap;
import net.minecraft.core.RegistrySetBuilder.RegistryStub;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataProvider;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryDataLoader.RegistryData;
import net.minecraft.util.Util;
import org.apache.commons.lang3.ArrayUtils;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FabricDataGenHelper {
   private static final Logger LOGGER = LoggerFactory.getLogger(FabricDataGenHelper.class);
   public static final boolean ENABLED = System.getProperty("fabric-api.datagen") != null;
   private static final String OUTPUT_DIR = System.getProperty("fabric-api.datagen.output-dir");
   private static final boolean STRICT_VALIDATION = System.getProperty("fabric-api.datagen.strict-validation") != null;
   private static final @Nullable String MOD_ID_FILTER = System.getProperty("fabric-api.datagen.modid");
   private static final String ENTRYPOINT_KEY = "fabric-datagen";
   private static final Map<Object, ResourceCondition[]> CONDITIONS_MAP = new IdentityHashMap<>();

   private FabricDataGenHelper() {
   }

   public static void run() {
      try {
         runInternal();
      } catch (Throwable t) {
         LOGGER.error(LogUtils.FATAL_MARKER, "Failed to run data generation", t);
         System.exit(-1);
      }
   }

   private static void runInternal() {
      Path outputDir = Paths.get(Objects.requireNonNull(OUTPUT_DIR, "No output dir provided with the 'fabric-api.datagen.output-dir' property"));
      List<EntrypointContainer<DataGeneratorEntrypoint>> dataGeneratorInitializers = FabricLoader.getInstance()
         .getEntrypointContainers("fabric-datagen", DataGeneratorEntrypoint.class);
      if (dataGeneratorInitializers.isEmpty()) {
         LOGGER.warn(
            "No data generator entrypoints are defined. Implement {} and add your class to the '{}' entrypoint key in your fabric.mod.json.",
            DataGeneratorEntrypoint.class.getName(),
            "fabric-datagen"
         );
      }

      List<DataGeneratorEntrypoint> entrypoints = dataGeneratorInitializers.stream().<DataGeneratorEntrypoint>map(EntrypointContainer::getEntrypoint).toList();
      CompletableFuture<Provider> registriesFuture = CompletableFuture.supplyAsync(() -> createHolderLookupProvider(entrypoints), Util.backgroundExecutor());
      Object2IntOpenHashMap<String> jsonKeySortOrders = (Object2IntOpenHashMap<String>)DataProvider.FIXED_ORDER_FIELDS;
      Object2IntOpenHashMap<String> defaultJsonKeySortOrders = new Object2IntOpenHashMap(jsonKeySortOrders);

      for (EntrypointContainer<DataGeneratorEntrypoint> entrypointContainer : dataGeneratorInitializers) {
         String id = entrypointContainer.getProvider().getMetadata().getId();
         if (MOD_ID_FILTER == null || id.equals(MOD_ID_FILTER)) {
            LOGGER.info("Running data generator for {}", id);

            try {
               DataGeneratorEntrypoint entrypoint = (DataGeneratorEntrypoint)entrypointContainer.getEntrypoint();
               String effectiveModId = entrypoint.getEffectiveModId();
               ModContainer modContainer = entrypointContainer.getProvider();
               HashSet<String> keys = new HashSet<>();
               entrypoint.addJsonKeySortOrders((key, value) -> {
                  Objects.requireNonNull(key, "Tried to register a priority for a null key");
                  jsonKeySortOrders.put(key, value);
                  keys.add(key);
               });
               if (effectiveModId != null) {
                  modContainer = (ModContainer)FabricLoader.getInstance()
                     .getModContainer(effectiveModId)
                     .orElseThrow(() -> new RuntimeException("Failed to find effective mod container for mod id (%s)".formatted(effectiveModId)));
               }

               FabricDataGenerator dataGenerator = new FabricDataGenerator(outputDir, modContainer, STRICT_VALIDATION, registriesFuture);
               entrypoint.onInitializeDataGenerator(dataGenerator);
               dataGenerator.run();
               jsonKeySortOrders.keySet().removeAll(keys);
               jsonKeySortOrders.putAll(defaultJsonKeySortOrders);
            } catch (Throwable t) {
               throw new RuntimeException("Failed to run data generator from mod (%s)".formatted(id), t);
            }
         }
      }
   }

   private static Provider createHolderLookupProvider(List<DataGeneratorEntrypoint> dataGeneratorInitializers) {
      List<RegistrySetBuilder> builders = new ArrayList<>();
      builders.add(VanillaRegistries.BUILDER);

      for (DataGeneratorEntrypoint entrypoint : dataGeneratorInitializers) {
         RegistrySetBuilder registryBuilder = new RegistrySetBuilder();
         entrypoint.buildRegistry(registryBuilder);
         builders.add(registryBuilder);
      }

      class BuilderData {
         final ResourceKey key;
         List<RegistryBootstrap<?>> bootstrapFunctions;
         Lifecycle lifecycle;

         BuilderData(ResourceKey key) {
            this.key = key;
            this.bootstrapFunctions = new ArrayList<>();
            this.lifecycle = Lifecycle.stable();
         }

         void with(RegistryStub<?> registryInfo) {
            this.bootstrapFunctions.add(registryInfo.bootstrap());
            this.lifecycle = registryInfo.lifecycle().add(this.lifecycle);
         }

         void apply(RegistrySetBuilder builder) {
            builder.add(this.key, this.lifecycle, this::bootstrap);
         }

         void bootstrap(BootstrapContext context) {
            for (RegistryBootstrap<?> function : this.bootstrapFunctions) {
               function.run(context);
            }
         }
      }

      Map<ResourceKey<?>, BuilderData> builderDataMap = new HashMap<>();

      for (RegistryData<?> key : DynamicRegistries.getBootstrappingRegistries()) {
         builderDataMap.computeIfAbsent(key.key(), x$0 -> new BuilderData(x$0));
      }

      for (RegistrySetBuilder builder : builders) {
         for (RegistryStub<?> info : builder.entries) {
            builderDataMap.computeIfAbsent(info.key(), x$0 -> new BuilderData(x$0)).with(info);
         }
      }

      RegistrySetBuilder merged = new RegistrySetBuilder();

      for (BuilderData value : builderDataMap.values()) {
         value.apply(merged);
      }

      Provider registryLookup = merged.build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
      VanillaRegistries.validateThatAllBiomeFeaturesHaveBiomeFilter(registryLookup);
      return registryLookup;
   }

   public static void addConditions(Object object, ResourceCondition[] conditions) {
      CONDITIONS_MAP.merge(object, conditions, ArrayUtils::addAll);
   }

   public static @Nullable ResourceCondition[] consumeConditions(Object object) {
      return CONDITIONS_MAP.remove(object);
   }

   public static void addConditions(JsonObject baseObject, ResourceCondition... conditions) {
      if (baseObject.has("fabric:load_conditions")) {
         throw new IllegalArgumentException("Object already has a condition entry: " + baseObject);
      }

      if (conditions != null && conditions.length != 0) {
         baseObject.add(
            "fabric:load_conditions", (JsonElement)ResourceCondition.LIST_CODEC.encodeStart(JsonOps.INSTANCE, Arrays.asList(conditions)).getOrThrow()
         );
      }
   }
}
