package net.fabricmc.fabric.api.event.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class PlayerPickItemEvents {
   public static final Event<PlayerPickItemEvents.PickItemFromBlock> BLOCK = EventFactory.createArrayBacked(
      PlayerPickItemEvents.PickItemFromBlock.class, callbacks -> (player, pos, state, includeData) -> {
         for (PlayerPickItemEvents.PickItemFromBlock callback : callbacks) {
            ItemStack stack = callback.onPickItemFromBlock(player, pos, state, includeData);
            if (stack != null) {
               return stack;
            }
         }

         return null;
      }
   );
   public static final Event<PlayerPickItemEvents.PickItemFromEntity> ENTITY = EventFactory.createArrayBacked(
      PlayerPickItemEvents.PickItemFromEntity.class, callbacks -> (player, entity, includeData) -> {
         for (PlayerPickItemEvents.PickItemFromEntity callback : callbacks) {
            ItemStack stack = callback.onPickItemFromEntity(player, entity, includeData);
            if (stack != null) {
               return stack;
            }
         }

         return null;
      }
   );

   private PlayerPickItemEvents() {
   }

   @FunctionalInterface
   public interface PickItemFromBlock {
      @Nullable ItemStack onPickItemFromBlock(ServerPlayer var1, BlockPos var2, BlockState var3, boolean var4);
   }

   @FunctionalInterface
   public interface PickItemFromEntity {
      @Nullable ItemStack onPickItemFromEntity(ServerPlayer var1, Entity var2, boolean var3);
   }
}
