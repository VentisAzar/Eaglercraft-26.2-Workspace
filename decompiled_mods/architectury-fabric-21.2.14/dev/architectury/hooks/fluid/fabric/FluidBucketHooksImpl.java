package dev.architectury.hooks.fluid.fabric;

import dev.architectury.mixin.fabric.BucketItemAccessor;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.material.Fluid;

public class FluidBucketHooksImpl {
   public static Fluid getFluid(BucketItem item) {
      return ((BucketItemAccessor)item).getContent();
   }
}
