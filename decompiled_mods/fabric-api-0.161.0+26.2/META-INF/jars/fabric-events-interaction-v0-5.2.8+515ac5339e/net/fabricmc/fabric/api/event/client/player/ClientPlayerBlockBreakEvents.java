package net.fabricmc.fabric.api.event.client.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientPlayerBlockBreakEvents {
   public static final Event<ClientPlayerBlockBreakEvents.After> AFTER = EventFactory.createArrayBacked(
      ClientPlayerBlockBreakEvents.After.class, listeners -> (level, player, pos, state) -> {
         for (ClientPlayerBlockBreakEvents.After event : listeners) {
            event.afterBlockBreak(level, player, pos, state);
         }
      }
   );

   private ClientPlayerBlockBreakEvents() {
   }

   @FunctionalInterface
   public interface After {
      void afterBlockBreak(ClientLevel var1, LocalPlayer var2, BlockPos var3, BlockState var4);
   }
}
