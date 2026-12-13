package net.fabricmc.fabric.api.event.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public interface UseEntityCallback {
   Event<UseEntityCallback> EVENT = EventFactory.createArrayBacked(UseEntityCallback.class, listeners -> (player, level, hand, entity, hitResult) -> {
      for (UseEntityCallback event : listeners) {
         InteractionResult result = event.interact(player, level, hand, entity, hitResult);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   });

   InteractionResult interact(Player var1, Level var2, InteractionHand var3, Entity var4, EntityHitResult var5);
}
