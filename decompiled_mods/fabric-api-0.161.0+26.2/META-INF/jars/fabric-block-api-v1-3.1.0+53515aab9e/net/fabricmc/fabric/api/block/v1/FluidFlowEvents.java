package net.fabricmc.fabric.api.block.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.FluidState;

public final class FluidFlowEvents {
   public static final Event<FluidFlowEvents.Allow> ALLOW = EventFactory.createArrayBacked(
      FluidFlowEvents.Allow.class, fluidFlowInteractionEvents -> (fluid, level, fluidPosition) -> {
         for (FluidFlowEvents.Allow event : fluidFlowInteractionEvents) {
            if (!event.allowFlow(fluid, level, fluidPosition)) {
               return false;
            }
         }

         return true;
      }
   );

   private FluidFlowEvents() {
   }

   @FunctionalInterface
   public interface Allow {
      boolean allowFlow(FluidState var1, LevelAccessor var2, BlockPos var3);
   }
}
