package net.fabricmc.fabric.api.event.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class PlayerBlockBreakEvents {
   public static final Event<PlayerBlockBreakEvents.Before> BEFORE = EventFactory.createArrayBacked(
      PlayerBlockBreakEvents.Before.class, listeners -> (level, player, pos, state, entity) -> {
         for (PlayerBlockBreakEvents.Before event : listeners) {
            boolean result = event.beforeBlockBreak(level, player, pos, state, entity);
            if (!result) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<PlayerBlockBreakEvents.After> AFTER = EventFactory.createArrayBacked(
      PlayerBlockBreakEvents.After.class, listeners -> (level, player, pos, state, entity) -> {
         for (PlayerBlockBreakEvents.After event : listeners) {
            event.afterBlockBreak(level, player, pos, state, entity);
         }
      }
   );
   public static final Event<PlayerBlockBreakEvents.Canceled> CANCELED = EventFactory.createArrayBacked(
      PlayerBlockBreakEvents.Canceled.class, listeners -> (level, player, pos, state, entity) -> {
         for (PlayerBlockBreakEvents.Canceled event : listeners) {
            event.onBlockBreakCanceled(level, player, pos, state, entity);
         }
      }
   );

   private PlayerBlockBreakEvents() {
   }

   @FunctionalInterface
   public interface After {
      void afterBlockBreak(Level var1, Player var2, BlockPos var3, BlockState var4, @Nullable BlockEntity var5);
   }

   @FunctionalInterface
   public interface Before {
      boolean beforeBlockBreak(Level var1, Player var2, BlockPos var3, BlockState var4, @Nullable BlockEntity var5);
   }

   @FunctionalInterface
   public interface Canceled {
      void onBlockBreakCanceled(Level var1, Player var2, BlockPos var3, BlockState var4, @Nullable BlockEntity var5);
   }
}
