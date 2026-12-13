package net.fabricmc.fabric.api.resource.conditions.v1;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jspecify.annotations.Nullable;

public interface ResourceCondition {
   Codec<ResourceCondition> CODEC = ResourceConditionType.TYPE_CODEC.dispatch("condition", ResourceCondition::getType, ResourceConditionType::codec);
   Codec<List<ResourceCondition>> LIST_CODEC = CODEC.listOf();
   Codec<ResourceCondition> CONDITION_CODEC = Codec.withAlternative(
      CODEC, LIST_CODEC, conditions -> ResourceConditions.and(conditions.toArray(new ResourceCondition[0]))
   );

   ResourceConditionType<?> getType();

   boolean test(@Nullable RegistryInfoLookup var1);
}
