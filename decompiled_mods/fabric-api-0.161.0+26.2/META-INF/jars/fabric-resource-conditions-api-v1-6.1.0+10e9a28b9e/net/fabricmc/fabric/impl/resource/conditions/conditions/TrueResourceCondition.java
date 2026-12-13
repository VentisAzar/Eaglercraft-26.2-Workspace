package net.fabricmc.fabric.impl.resource.conditions.conditions;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.DefaultResourceConditionTypes;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jspecify.annotations.Nullable;

public class TrueResourceCondition implements ResourceCondition {
   public static final MapCodec<TrueResourceCondition> CODEC = MapCodec.unit(TrueResourceCondition::new);

   @Override
   public ResourceConditionType<?> getType() {
      return DefaultResourceConditionTypes.TRUE;
   }

   @Override
   public boolean test(@Nullable RegistryInfoLookup registryInfo) {
      return true;
   }
}
