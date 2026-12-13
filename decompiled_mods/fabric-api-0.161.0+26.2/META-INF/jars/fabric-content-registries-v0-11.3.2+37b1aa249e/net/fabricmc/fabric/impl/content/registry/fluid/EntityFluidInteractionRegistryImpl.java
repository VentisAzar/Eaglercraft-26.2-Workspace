package net.fabricmc.fabric.impl.content.registry.fluid;

import java.util.Collection;
import java.util.HashMap;
import java.util.Objects;
import net.fabricmc.fabric.api.registry.fluid.FluidBehavior;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public final class EntityFluidInteractionRegistryImpl {
   private static final HashMap<TagKey<Fluid>, FluidBehavior> TRACKED_FLUIDS = new HashMap<>();

   public static void register(TagKey<Fluid> fluidTagKey, FluidBehavior behaviour) {
      TRACKED_FLUIDS.put(fluidTagKey, behaviour);
   }

   public static Collection<TagKey<Fluid>> getTrackedFluids() {
      return TRACKED_FLUIDS.keySet();
   }

   public static FluidBehavior getFluidBehavior(TagKey<Fluid> tagKey) {
      return Objects.requireNonNull(TRACKED_FLUIDS.get(tagKey));
   }
}
