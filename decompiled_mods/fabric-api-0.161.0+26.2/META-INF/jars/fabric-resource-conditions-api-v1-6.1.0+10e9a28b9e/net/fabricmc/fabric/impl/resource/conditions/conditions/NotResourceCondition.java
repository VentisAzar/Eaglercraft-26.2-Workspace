package net.fabricmc.fabric.impl.resource.conditions.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.DefaultResourceConditionTypes;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jspecify.annotations.Nullable;

public record NotResourceCondition(ResourceCondition condition) implements ResourceCondition {
   public static final MapCodec<NotResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(ResourceCondition.CODEC.fieldOf("value").forGetter(NotResourceCondition::condition))
         .apply(instance, NotResourceCondition::new)
   );

   @Override
   public ResourceConditionType<?> getType() {
      return DefaultResourceConditionTypes.NOT;
   }

   @Override
   public boolean test(@Nullable RegistryInfoLookup registryInfo) {
      return !this.condition().test(registryInfo);
   }
}
