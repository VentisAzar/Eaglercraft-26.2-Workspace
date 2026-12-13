package net.fabricmc.fabric.impl.resource.conditions.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.DefaultResourceConditionTypes;
import net.fabricmc.fabric.impl.resource.conditions.ResourceConditionsImpl;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jspecify.annotations.Nullable;

public record AndResourceCondition(List<ResourceCondition> conditions) implements ResourceCondition {
   public static final MapCodec<AndResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ResourceCondition.CODEC.listOf().fieldOf("values").forGetter(AndResourceCondition::conditions))
         .apply(instance, AndResourceCondition::new)
   );

   @Override
   public ResourceConditionType<?> getType() {
      return DefaultResourceConditionTypes.AND;
   }

   @Override
   public boolean test(@Nullable RegistryInfoLookup registryInfo) {
      return ResourceConditionsImpl.conditionsMet(this.conditions(), registryInfo, true);
   }
}
