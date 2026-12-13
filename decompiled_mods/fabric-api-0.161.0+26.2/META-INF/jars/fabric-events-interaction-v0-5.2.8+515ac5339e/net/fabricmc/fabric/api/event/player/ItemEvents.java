package net.fabricmc.fabric.api.event.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public interface ItemEvents {
   Event<ItemEvents.UseOnCallback> USE_ON = EventFactory.createArrayBacked(ItemEvents.UseOnCallback.class, listeners -> useOnContext -> {
      for (ItemEvents.UseOnCallback event : listeners) {
         InteractionResult result = event.useOn(useOnContext);
         if (result != null) {
            return result;
         }
      }

      return null;
   });
   Event<ItemEvents.UseCallback> USE = EventFactory.createArrayBacked(ItemEvents.UseCallback.class, listeners -> (level, player, interactionHand) -> {
      for (ItemEvents.UseCallback event : listeners) {
         InteractionResult result = event.use(level, player, interactionHand);
         if (result != null) {
            return result;
         }
      }

      return null;
   });

   @FunctionalInterface
   interface UseCallback {
      @Nullable InteractionResult use(Level var1, Player var2, InteractionHand var3);
   }

   @FunctionalInterface
   interface UseOnCallback {
      @Nullable InteractionResult useOn(UseOnContext var1);
   }
}
