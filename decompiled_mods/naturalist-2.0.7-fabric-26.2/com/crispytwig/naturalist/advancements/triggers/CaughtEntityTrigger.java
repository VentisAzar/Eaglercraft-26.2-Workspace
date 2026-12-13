package com.crispytwig.naturalist.advancements.triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger.SimpleInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class CaughtEntityTrigger extends SimpleCriterionTrigger<CaughtEntityTrigger.TriggerInstance> {
   @NotNull
   public Codec<CaughtEntityTrigger.TriggerInstance> codec() {
      return CaughtEntityTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer player, ItemStack stack) {
      this.trigger(player, triggerInstance -> triggerInstance.matches(stack));
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item) implements SimpleInstance {
      public static final Codec<CaughtEntityTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(CaughtEntityTrigger.TriggerInstance::player),
               ItemPredicate.CODEC.optionalFieldOf("item").forGetter(CaughtEntityTrigger.TriggerInstance::item)
            )
            .apply(instance, CaughtEntityTrigger.TriggerInstance::new)
      );

      public boolean matches(ItemStack stack) {
         return this.item.isEmpty() || this.item.get().test(stack);
      }
   }
}
