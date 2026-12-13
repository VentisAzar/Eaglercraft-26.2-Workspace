package net.fabricmc.fabric.api.registry.fluid;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class EntityFluidInteractionRegistry {
   private EntityFluidInteractionRegistry() {
   }

   public static void register(TagKey<Fluid> fluid, FluidBehavior behavior) {
      Objects.requireNonNull(fluid, "fluid can't be null!");
      Objects.requireNonNull(behavior, "behavior can't be null!");
      EntityFluidInteractionRegistryImpl.register(fluid, behavior);
   }

   public static @Nullable FluidBehavior getFluidBehavior(TagKey<Fluid> fluid) {
      Objects.requireNonNull(fluid, "fluid can't be null!");
      return EntityFluidInteractionRegistryImpl.getFluidBehavior(fluid);
   }

   public static Collection<TagKey<Fluid>> getCustomInteractableFluids() {
      return Collections.unmodifiableCollection(EntityFluidInteractionRegistryImpl.getTrackedFluids());
   }
}
