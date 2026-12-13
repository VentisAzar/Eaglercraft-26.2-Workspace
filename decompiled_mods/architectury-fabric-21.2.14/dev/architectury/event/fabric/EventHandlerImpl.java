package dev.architectury.event.fabric;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.ChatEvent;
import dev.architectury.event.events.common.ChunkEvent;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.LootEvent;
import dev.architectury.event.events.common.MobEffectEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.impl.fabric.ChatComponentImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.Join;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.Leave;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents.AfterAdd;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents.AllowAdd;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents.AllowEarlyRemove;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TagsLoaded;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.EquipmentChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.Unload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SyncDataPackContents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndLevelTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartLevelTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartTick;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.BlockEvents.UseItemOnCallback;
import net.fabricmc.fabric.api.event.player.BlockEvents.UseWithoutItemCallback;
import net.fabricmc.fabric.api.event.player.ItemEvents.UseCallback;
import net.fabricmc.fabric.api.event.player.ItemEvents.UseOnCallback;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents.PickItemFromBlock;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents.PickItemFromEntity;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents.Modify;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents.Replace;
import net.fabricmc.fabric.api.message.v1.ServerMessageDecoratorEvent;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.AllowChatMessage;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents.StartTracking;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents.StopTracking;
import net.minecraft.network.chat.ChatDecorator;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

public class EventHandlerImpl {
   public static void registerCommon() {
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)instance -> LifecycleEvent.SERVER_BEFORE_START.invoker().stateChanged(instance));
      ServerLifecycleEvents.SERVER_STARTED.register((ServerStarted)instance -> LifecycleEvent.SERVER_STARTED.invoker().stateChanged(instance));
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)instance -> LifecycleEvent.SERVER_STOPPING.invoker().stateChanged(instance));
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)instance -> LifecycleEvent.SERVER_STOPPED.invoker().stateChanged(instance));
      ServerTickEvents.START_SERVER_TICK.register((StartTick)instance -> TickEvent.SERVER_PRE.invoker().tick(instance));
      ServerTickEvents.END_SERVER_TICK.register((EndTick)instance -> TickEvent.SERVER_POST.invoker().tick(instance));
      ServerTickEvents.START_LEVEL_TICK.register((StartLevelTick)instance -> TickEvent.SERVER_LEVEL_PRE.invoker().tick(instance));
      ServerTickEvents.END_LEVEL_TICK.register((EndLevelTick)instance -> TickEvent.SERVER_LEVEL_POST.invoker().tick(instance));
      ServerPlayerEvents.JOIN.register((Join)player -> PlayerEvent.PLAYER_JOIN.invoker().join(player));
      ServerPlayerEvents.LEAVE.register((Leave)player -> PlayerEvent.PLAYER_QUIT.invoker().quit(player));
      ServerLevelEvents.LOAD.register((Load)(server, world) -> LifecycleEvent.SERVER_LEVEL_LOAD.invoker().act(world));
      ServerLevelEvents.UNLOAD.register((Unload)(server, world) -> LifecycleEvent.SERVER_LEVEL_UNLOAD.invoker().act(world));
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, selection) -> CommandRegistrationEvent.EVENT
               .invoker()
               .register(dispatcher, registry, selection)
         );
      UseItemCallback.EVENT.register((UseItemCallback)(player, world, hand) -> InteractionEvent.RIGHT_CLICK_ITEM.invoker().click(player, hand).asMinecraft());
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(player, world, hand, hitResult) -> InteractionEvent.RIGHT_CLICK_BLOCK
               .invoker()
               .click(player, hand, hitResult.getBlockPos(), hitResult.getDirection())
               .asMinecraft()
         );
      AttackBlockCallback.EVENT
         .register(
            (AttackBlockCallback)(player, world, hand, pos, face) -> InteractionEvent.LEFT_CLICK_BLOCK.invoker().click(player, hand, pos, face).asMinecraft()
         );
      AttackEntityCallback.EVENT
         .register(
            (AttackEntityCallback)(player, world, hand, entity, hitResult) -> PlayerEvent.ATTACK_ENTITY
               .invoker()
               .attack(player, world, entity, hand, hitResult)
               .asMinecraft()
         );
      BlockEvents.USE_ITEM_ON
         .register(
            (UseItemOnCallback)(stack, state, level, pos, player, hand, hitResult) -> orNull(
               InteractionEvent.USE_ITEM_ON_BLOCK.invoker().useItemOn(level, player, hand, stack, state, hitResult)
            )
         );
      BlockEvents.USE_WITHOUT_ITEM
         .register(
            (UseWithoutItemCallback)(state, level, pos, player, hitResult) -> orNull(
               InteractionEvent.USE_BLOCK_WITHOUT_ITEM.invoker().useWithoutItem(level, player, state, hitResult)
            )
         );
      ItemEvents.USE_ON.register((UseOnCallback)context -> orNull(InteractionEvent.USE_ITEM_ON.invoker().useOn(context)));
      ItemEvents.USE.register((UseCallback)(level, player, hand) -> orNull(InteractionEvent.USE_ITEM.invoker().use(level, player, hand)));
      PlayerPickItemEvents.BLOCK.register((PickItemFromBlock)(player, pos, state, includeData) -> {
         CompoundEventResult<ItemStack> result = InteractionEvent.PICK_ITEM_FROM_BLOCK.invoker().pick(player, pos, state, includeData);
         return result.isPresent() ? result.object() : null;
      });
      PlayerPickItemEvents.ENTITY.register((PickItemFromEntity)(player, entity, includeData) -> {
         CompoundEventResult<ItemStack> result = InteractionEvent.PICK_ITEM_FROM_ENTITY.invoker().pick(player, entity, includeData);
         return result.isPresent() ? result.object() : null;
      });
      LootTableEvents.MODIFY
         .register(
            (Modify)(key, tableBuilder, source, provider) -> LootEvent.MODIFY_LOOT_TABLE
               .invoker()
               .modifyLootTable(provider, key, new LootTableModificationContextImpl(tableBuilder), source.isBuiltin())
         );
      ServerMessageDecoratorEvent.EVENT.register(ServerMessageDecoratorEvent.CONTENT_PHASE, (ChatDecorator)(player, component) -> {
         ChatEvent.ChatComponent chatComponent = new ChatComponentImpl(component);
         ChatEvent.DECORATE.invoker().decorate(player, chatComponent);
         return chatComponent.get();
      });
      ServerMessageEvents.ALLOW_CHAT_MESSAGE
         .register((AllowChatMessage)(message, sender, params) -> !ChatEvent.RECEIVED.invoker().received(sender, message.decoratedContent()).isFalse());
      LootTableEvents.REPLACE.register((Replace)(key, original, source, provider) -> {
         CompoundEventResult<LootTable> result = LootEvent.REPLACE_LOOT_TABLE.invoker().replaceLootTable(provider, key, original);
         return result.isPresent() ? result.object() : null;
      });
      ServerEntityEvents.ENTITY_UNLOAD
         .register((net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload)(entity, level) -> EntityEvent.REMOVE.invoker().remove(entity, level));
      ServerEntityEvents.EQUIPMENT_CHANGE
         .register(
            (EquipmentChange)(entity, slot, previousStack, currentStack) -> EntityEvent.EQUIPMENT_CHANGE
               .invoker()
               .change(entity, slot, previousStack, currentStack)
         );
      EntityTrackingEvents.START_TRACKING
         .register((StartTracking)(trackedEntity, player) -> EntityEvent.START_TRACKING.invoker().startTracking(trackedEntity, player));
      EntityTrackingEvents.STOP_TRACKING
         .register((StopTracking)(trackedEntity, player) -> EntityEvent.STOP_TRACKING.invoker().stopTracking(trackedEntity, player));
      ServerLivingEntityEvents.AFTER_DAMAGE
         .register(
            (AfterDamage)(entity, source, baseDamageTaken, damageTaken, blocked) -> EntityEvent.LIVING_DAMAGE_POST
               .invoker()
               .damage(entity, source, baseDamageTaken, damageTaken, blocked)
         );
      ServerMobEffectEvents.ALLOW_ADD
         .register((AllowAdd)(effectInstance, entity, ctx) -> !MobEffectEvent.ALLOW_ADD.invoker().allowAdd(entity, effectInstance).isFalse());
      ServerMobEffectEvents.AFTER_ADD.register((AfterAdd)(effectInstance, entity, ctx) -> MobEffectEvent.AFTER_ADD.invoker().afterAdd(entity, effectInstance));
      ServerMobEffectEvents.ALLOW_EARLY_REMOVE
         .register((AllowEarlyRemove)(effectInstance, entity, ctx) -> !MobEffectEvent.ALLOW_REMOVE.invoker().allowRemove(entity, effectInstance).isFalse());
      ServerChunkEvents.CHUNK_LOAD
         .register(
            (net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Load)(level, chunk, generated) -> ChunkEvent.LOAD
               .invoker()
               .load(chunk, level, generated)
         );
      ServerChunkEvents.CHUNK_UNLOAD
         .register((net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Unload)(level, chunk) -> ChunkEvent.UNLOAD.invoker().unload(chunk, level));
      CommonLifecycleEvents.TAGS_LOADED.register((TagsLoaded)(registries, client) -> LifecycleEvent.TAGS_UPDATED.invoker().tagsUpdated(registries, client));
      ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS
         .register((SyncDataPackContents)(player, joined) -> LifecycleEvent.DATAPACK_SYNC.invoker().sync(player, joined));
   }

   @Environment(EnvType.SERVER)
   public static void registerServer() {
   }

   @Nullable
   private static InteractionResult orNull(EventResult result) {
      return result.interruptsFurtherEvaluation() ? result.asMinecraft() : null;
   }
}
