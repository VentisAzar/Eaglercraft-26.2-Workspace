package dev.architectury.event.events.common;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public interface InteractionEvent {
   Event<InteractionEvent.LeftClickBlock> LEFT_CLICK_BLOCK = EventFactory.createEventResult();
   Event<InteractionEvent.RightClickBlock> RIGHT_CLICK_BLOCK = EventFactory.createEventResult();
   Event<InteractionEvent.RightClickItem> RIGHT_CLICK_ITEM = EventFactory.createEventResult();
   Event<InteractionEvent.ClientLeftClickAir> CLIENT_LEFT_CLICK_AIR = EventFactory.createLoop();
   Event<InteractionEvent.ClientRightClickAir> CLIENT_RIGHT_CLICK_AIR = EventFactory.createLoop();
   Event<InteractionEvent.InteractEntity> INTERACT_ENTITY = EventFactory.createEventResult();
   Event<InteractionEvent.FarmlandTrample> FARMLAND_TRAMPLE = EventFactory.createEventResult();
   Event<InteractionEvent.UseItemOnBlock> USE_ITEM_ON_BLOCK = EventFactory.createEventResult();
   Event<InteractionEvent.UseBlockWithoutItem> USE_BLOCK_WITHOUT_ITEM = EventFactory.createEventResult();
   Event<InteractionEvent.UseItemOn> USE_ITEM_ON = EventFactory.createEventResult();
   Event<InteractionEvent.UseItem> USE_ITEM = EventFactory.createEventResult();
   Event<InteractionEvent.PickItemFromBlock> PICK_ITEM_FROM_BLOCK = EventFactory.createCompoundEventResult();
   Event<InteractionEvent.PickItemFromEntity> PICK_ITEM_FROM_ENTITY = EventFactory.createCompoundEventResult();
   Event<InteractionEvent.ClientPreAttack> CLIENT_PRE_ATTACK = EventFactory.createEventResult();

   interface ClientLeftClickAir {
      void click(Player var1, InteractionHand var2);
   }

   interface ClientPreAttack {
      EventResult preAttack(Player var1, int var2);
   }

   interface ClientRightClickAir {
      void click(Player var1, InteractionHand var2);
   }

   interface FarmlandTrample {
      EventResult trample(Level var1, BlockPos var2, BlockState var3, double var4, Entity var6);
   }

   interface InteractEntity {
      EventResult interact(Player var1, Entity var2, InteractionHand var3);
   }

   interface LeftClickBlock {
      EventResult click(Player var1, InteractionHand var2, BlockPos var3, Direction var4);
   }

   interface PickItemFromBlock {
      CompoundEventResult<ItemStack> pick(ServerPlayer var1, BlockPos var2, BlockState var3, boolean var4);
   }

   interface PickItemFromEntity {
      CompoundEventResult<ItemStack> pick(ServerPlayer var1, Entity var2, boolean var3);
   }

   interface RightClickBlock {
      EventResult click(Player var1, InteractionHand var2, BlockPos var3, Direction var4);
   }

   interface RightClickItem {
      EventResult click(Player var1, InteractionHand var2);
   }

   interface UseBlockWithoutItem {
      EventResult useWithoutItem(Level var1, Player var2, BlockState var3, BlockHitResult var4);
   }

   interface UseItem {
      EventResult use(Level var1, Player var2, InteractionHand var3);
   }

   interface UseItemOn {
      EventResult useOn(UseOnContext var1);
   }

   interface UseItemOnBlock {
      EventResult useItemOn(Level var1, Player var2, InteractionHand var3, ItemStack var4, BlockState var5, BlockHitResult var6);
   }
}
