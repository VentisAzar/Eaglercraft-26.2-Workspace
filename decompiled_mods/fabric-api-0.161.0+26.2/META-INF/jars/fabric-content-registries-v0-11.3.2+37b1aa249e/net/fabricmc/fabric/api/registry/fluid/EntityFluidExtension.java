package net.fabricmc.fabric.api.registry.fluid;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public interface EntityFluidExtension {
   default boolean isInFluid(TagKey<Fluid> type) {
      throw new AssertionError("Implemented in Mixin");
   }
}
