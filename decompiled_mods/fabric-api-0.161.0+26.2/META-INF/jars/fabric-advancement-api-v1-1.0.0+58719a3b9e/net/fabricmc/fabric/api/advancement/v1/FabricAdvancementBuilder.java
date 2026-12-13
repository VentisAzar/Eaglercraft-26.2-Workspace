package net.fabricmc.fabric.api.advancement.v1;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface FabricAdvancementBuilder {
   default Map<String, Criterion<?>> getCriteria() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Builder updateCriteria(Map<String, Criterion<?>> criteria) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Builder removeCriterion(String name) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Builder requireCriterion(String name) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Builder requireCriteria(List<String> names) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default AdvancementRequirements getRequirements() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Optional<Identifier> getParent() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default Optional<DisplayInfo> getDisplay() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default AdvancementRewards getRewards() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default boolean isSendsTelemetryEvent() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   static Builder copyOf(Advancement advancement) {
      Builder builder = new Builder();
      advancement.parent().ifPresent(builder::parent);
      advancement.criteria().forEach(builder::addCriterion);
      builder.requirements(advancement.requirements());
      builder.rewards(advancement.rewards());
      advancement.display().ifPresent(builder::display);
      if (advancement.sendsTelemetryEvent()) {
         builder.sendsTelemetryEvent();
      }

      return builder;
   }
}
