package net.fabricmc.fabric.mixin.advancement;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.fabricmc.fabric.api.advancement.v1.FabricAdvancementBuilder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Builder.class)
public abstract class AdvancementBuilderMixin implements FabricAdvancementBuilder {
   @Shadow
   @Final
   private com.google.common.collect.ImmutableMap.Builder<String, Criterion<?>> criteria;
   @Shadow
   private Optional<Identifier> parent;
   @Shadow
   private Optional<DisplayInfo> display;
   @Shadow
   private AdvancementRewards rewards;
   @Shadow
   private Optional<AdvancementRequirements> requirements;
   @Shadow
   private boolean sendsTelemetryEvent;
   @Unique
   private @Nullable Map<String, Criterion<?>> modifiedCriteria;

   @Unique
   private Builder self() {
      return (Builder)this;
   }

   @Unique
   private Map<String, Criterion<?>> mutableCriteria() {
      if (this.modifiedCriteria == null) {
         this.modifiedCriteria = new LinkedHashMap<>(this.criteria.buildOrThrow());
      }

      return this.modifiedCriteria;
   }

   @Unique
   private void pureRequirements() {
      if (!this.requirements.isEmpty()) {
         Map<String, Criterion<?>> criteria = this.mutableCriteria();
         List<List<String>> groups = new ArrayList<>();

         for (List<String> group : this.requirements.get().requirements()) {
            List<String> prunedGroup = group.stream().filter(criteria::containsKey).toList();
            if (!prunedGroup.isEmpty()) {
               groups.add(prunedGroup);
            }
         }

         this.requirements = Optional.of(new AdvancementRequirements(groups));
      }
   }

   @Override
   public Map<String, Criterion<?>> getCriteria() {
      return Map.copyOf((Map<? extends String, ? extends Criterion<?>>)(this.modifiedCriteria != null ? this.modifiedCriteria : this.criteria.buildOrThrow()));
   }

   @Override
   public Builder updateCriteria(Map<String, Criterion<?>> criteria) {
      Objects.requireNonNull(criteria, "criteria cannot be null");
      this.modifiedCriteria = new LinkedHashMap<>(criteria);
      this.pureRequirements();
      return this.self();
   }

   @Override
   public Builder removeCriterion(String name) {
      Objects.requireNonNull(name, "criterion name cannot be null");
      if (this.mutableCriteria().remove(name) != null) {
         this.pureRequirements();
      }

      return this.self();
   }

   @Override
   public Builder requireCriterion(String name) {
      Objects.requireNonNull(name, "criterion name cannot be null");
      return this.requireCriteria(List.of(name));
   }

   @Override
   public Builder requireCriteria(List<String> names) {
      Objects.requireNonNull(names, "criteria names cannot be null");
      List<List<String>> newRequirements = new ArrayList<>();
      this.requirements.ifPresent(existing -> newRequirements.addAll(existing.requirements()));
      newRequirements.add(List.copyOf(names));
      this.requirements = Optional.of(new AdvancementRequirements(newRequirements));
      return this.self();
   }

   @Override
   public AdvancementRequirements getRequirements() {
      return this.requirements.orElse(AdvancementRequirements.EMPTY);
   }

   @Override
   public Optional<Identifier> getParent() {
      return this.parent;
   }

   @Override
   public Optional<DisplayInfo> getDisplay() {
      return this.display;
   }

   @Override
   public AdvancementRewards getRewards() {
      return this.rewards;
   }

   @Override
   public boolean isSendsTelemetryEvent() {
      return this.sendsTelemetryEvent;
   }

   @Inject(
      method = "addCriterion(Ljava/lang/String;Lnet/minecraft/advancements/triggers/Criterion;)Lnet/minecraft/advancements/Advancement$Builder;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void addModifiedCriterion(String name, Criterion<?> criterion, CallbackInfoReturnable<Builder> cir) {
      if (this.modifiedCriteria != null) {
         this.modifiedCriteria.put(name, criterion);
         cir.setReturnValue(this.self());
      }
   }

   @ModifyReceiver(
      method = "build(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/advancements/AdvancementHolder;",
      at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;buildOrThrow()Lcom/google/common/collect/ImmutableMap;")
   )
   private com.google.common.collect.ImmutableMap.Builder<String, Criterion<?>> useModifiedCriteria(
      com.google.common.collect.ImmutableMap.Builder<String, Criterion<?>> original
   ) {
      if (this.modifiedCriteria == null) {
         return original;
      }

      com.google.common.collect.ImmutableMap.Builder<String, Criterion<?>> builder = ImmutableMap.builder();
      builder.putAll(this.modifiedCriteria);
      return builder;
   }
}
