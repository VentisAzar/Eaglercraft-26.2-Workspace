package net.fabricmc.fabric.impl.resource.conditions.conditions;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.DefaultResourceConditionTypes;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jspecify.annotations.Nullable;

public class FalseResourceCondition implements ResourceCondition {
   public static final MapCodec<FalseResourceCondition> CODEC = MapCodec.unit(FalseResourceCondition::new);

   @Override
   public ResourceConditionType<?> getType() {
      return DefaultResourceConditionTypes.FALSE;
   }

   @Override
   public boolean test(@Nullable RegistryInfoLookup registryInfo) {
      return false;
   }
}
