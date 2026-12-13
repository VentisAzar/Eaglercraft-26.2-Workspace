package dev.architectury.event.events.common;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface LootEvent {
   Event<LootEvent.ModifyLootTable> MODIFY_LOOT_TABLE = EventFactory.createLoop();
   Event<LootEvent.ReplaceLootTable> REPLACE_LOOT_TABLE = EventFactory.createCompoundEventResult();

   @NonExtendable
   interface LootTableModificationContext {
      void addPool(Builder var1);
   }

   @FunctionalInterface
   interface ModifyLootTable {
      @Deprecated(forRemoval = true)
      void modifyLootTable(ResourceKey<LootTable> var1, LootEvent.LootTableModificationContext var2, boolean var3);

      default void modifyLootTable(Provider registries, ResourceKey<LootTable> key, LootEvent.LootTableModificationContext context, boolean builtin) {
         this.modifyLootTable(key, context, builtin);
      }
   }

   @FunctionalInterface
   interface ReplaceLootTable {
      CompoundEventResult<LootTable> replaceLootTable(Provider var1, ResourceKey<LootTable> var2, LootTable var3);
   }
}
