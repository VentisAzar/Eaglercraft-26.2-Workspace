package dev.architectury.hooks.fluid.fabric;

import dev.architectury.mixin.fabric.LiquidBlockAccessor;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;

public class LiquidBlockHooksImpl {
   public static FlowingFluid getFluid(LiquidBlock block) {
      return ((LiquidBlockAccessor)block).getFluid();
   }
}
