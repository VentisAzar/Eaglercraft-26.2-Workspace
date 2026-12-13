package dev.architectury.event.fabric;

import dev.architectury.event.events.common.LootEvent;
import net.minecraft.world.level.storage.loot.LootTable.Builder;

final class LootTableModificationContextImpl implements LootEvent.LootTableModificationContext {
   private final Builder tableBuilder;

   LootTableModificationContextImpl(Builder tableBuilder) {
      this.tableBuilder = tableBuilder;
   }

   @Override
   public void addPool(net.minecraft.world.level.storage.loot.LootPool.Builder pool) {
      this.tableBuilder.withPool(pool);
   }
}
