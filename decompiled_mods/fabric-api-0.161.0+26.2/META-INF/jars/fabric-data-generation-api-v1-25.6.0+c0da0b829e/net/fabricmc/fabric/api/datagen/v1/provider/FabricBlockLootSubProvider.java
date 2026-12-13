package net.fabricmc.fabric.api.datagen.v1.provider;

import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.impl.datagen.loot.FabricLootTableProviderImpl;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public abstract class FabricBlockLootSubProvider extends BlockLootSubProvider implements FabricLootTableSubProvider {
   private final FabricPackOutput output;
   private final Set<Identifier> excludedFromStrictValidation = new HashSet<>();
   private final CompletableFuture<Provider> registriesFuture;

   protected FabricBlockLootSubProvider(FabricPackOutput packOutput, CompletableFuture<Provider> registriesFuture) {
      super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), registriesFuture.join());
      this.output = packOutput;
      this.registriesFuture = registriesFuture;
   }

   public abstract void generate();

   public void excludeFromStrictValidation(Block block) {
      this.excludedFromStrictValidation.add(BuiltInRegistries.BLOCK.getKey(block));
   }

   public void generate(BiConsumer<ResourceKey<LootTable>, Builder> biConsumer) {
      this.generate();

      for (Entry<ResourceKey<LootTable>, Builder> entry : this.map.entrySet()) {
         ResourceKey<LootTable> resourceKey = entry.getKey();
         biConsumer.accept(resourceKey, entry.getValue());
      }

      if (this.output.isStrictValidationEnabled()) {
         Set<Identifier> missing = Sets.newHashSet();

         for (Identifier blockId : BuiltInRegistries.BLOCK.keySet()) {
            if (blockId.getNamespace().equals(this.output.getModId())) {
               Optional<ResourceKey<LootTable>> blockLootTableId = ((Block)BuiltInRegistries.BLOCK.getValue(blockId)).getLootTable();
               if (blockLootTableId.isPresent()
                  && blockLootTableId.get().identifier().getNamespace().equals(this.output.getModId())
                  && !this.map.containsKey(blockLootTableId.get())) {
                  missing.add(blockId);
               }
            }
         }

         missing.removeAll(this.excludedFromStrictValidation);
         if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing loot table(s) for %s".formatted(missing));
         }
      }
   }

   public CompletableFuture<?> run(CachedOutput output) {
      return FabricLootTableProviderImpl.run(output, this, LootContextParamSets.BLOCK, this.output, this.registriesFuture);
   }

   public String getName() {
      return "Block Loot Tables";
   }
}
