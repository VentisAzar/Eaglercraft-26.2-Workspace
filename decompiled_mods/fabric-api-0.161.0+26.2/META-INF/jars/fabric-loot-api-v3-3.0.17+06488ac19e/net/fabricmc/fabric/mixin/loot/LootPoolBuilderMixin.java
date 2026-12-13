package net.fabricmc.fabric.mixin.loot;

import java.util.Collection;
import net.fabricmc.fabric.api.loot.v3.FabricLootPoolBuilder;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Builder.class)
abstract class LootPoolBuilderMixin implements FabricLootPoolBuilder {
   @Shadow
   @Final
   private com.google.common.collect.ImmutableList.Builder<LootPoolEntryContainer> entries;
   @Shadow
   @Final
   private com.google.common.collect.ImmutableList.Builder<LootItemCondition> conditions;
   @Shadow
   @Final
   private com.google.common.collect.ImmutableList.Builder<LootItemFunction> functions;

   @Unique
   private Builder self() {
      return (Builder)this;
   }

   @Override
   public Builder add(LootPoolEntryContainer entry) {
      this.entries.add(entry);
      return this.self();
   }

   @Override
   public Builder add(Collection<? extends LootPoolEntryContainer> entries) {
      this.entries.addAll(entries);
      return this.self();
   }

   @Override
   public Builder when(LootItemCondition condition) {
      this.conditions.add(condition);
      return this.self();
   }

   @Override
   public Builder when(Collection<? extends LootItemCondition> conditions) {
      this.conditions.addAll(conditions);
      return this.self();
   }

   @Override
   public Builder apply(LootItemFunction function) {
      this.functions.add(function);
      return this.self();
   }

   @Override
   public Builder apply(Collection<? extends LootItemFunction> functions) {
      this.functions.addAll(functions);
      return this.self();
   }
}
