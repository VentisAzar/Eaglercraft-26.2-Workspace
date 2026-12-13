package dev.worldgen.lithostitched.platform.fabric.resource;

import com.mojang.serialization.MapCodec;
import dev.worldgen.lithostitched.Lithostitched;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import org.jetbrains.annotations.Nullable;

public class BreaksSeedParityCondition implements ResourceCondition {
   public static final MapCodec<BreaksSeedParityCondition> CODEC = MapCodec.unit(BreaksSeedParityCondition::new);
   public static final ResourceConditionType<BreaksSeedParityCondition> TYPE = ResourceConditionType.create(Lithostitched.id("breaks_seed_parity"), CODEC);

   public ResourceConditionType<?> getType() {
      return TYPE;
   }

   public boolean test(@Nullable RegistryInfoLookup registryLookup) {
      return Lithostitched.breaksSeedParity();
   }
}
