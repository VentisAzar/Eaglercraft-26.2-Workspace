package net.fabricmc.fabric.impl.datagen.loot;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLootTableSubProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.LootTable;

public final class FabricLootTableProviderImpl {
   public static CompletableFuture<?> run(
      CachedOutput cache,
      FabricLootTableSubProvider provider,
      ContextKeySet contextParamSet,
      FabricPackOutput packOutput,
      CompletableFuture<Provider> registryLookupFuture
   ) {
      HashMap<Identifier, LootTable> builders = Maps.newHashMap();
      HashMap<Identifier, ResourceCondition[]> conditionMap = new HashMap<>();
      return registryLookupFuture.thenCompose(lookup -> {
         provider.generate((resourceKey, builder) -> {
            ResourceCondition[] conditions = FabricDataGenHelper.consumeConditions(builder);
            conditionMap.put(resourceKey.identifier(), conditions);
            if (builders.put(resourceKey.identifier(), builder.setParamSet(contextParamSet).build()) != null) {
               throw new IllegalStateException("Duplicate loot table " + resourceKey.identifier());
            }
         });
         RegistryOps<JsonElement> ops = lookup.createSerializationContext(JsonOps.INSTANCE);
         List<CompletableFuture<?>> futures = new ArrayList<>();

         for (Entry<Identifier, LootTable> entry : builders.entrySet()) {
            JsonObject tableJson = (JsonObject)LootTable.DIRECT_CODEC.encodeStart(ops, entry.getValue()).getOrThrow(IllegalStateException::new);
            FabricDataGenHelper.addConditions(tableJson, conditionMap.remove(entry.getKey()));
            futures.add(DataProvider.saveStable(cache, tableJson, getOutputPath(packOutput, entry.getKey())));
         }

         return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
      });
   }

   private static Path getOutputPath(FabricPackOutput packOutput, Identifier lootTableId) {
      return packOutput.createRegistryElementsPathProvider(Registries.LOOT_TABLE).json(lootTableId);
   }

   private FabricLootTableProviderImpl() {
   }
}
