package net.fabricmc.fabric.api.entity.event.v1.effect;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class ServerMobEffectEvents {
   public static final Event<ServerMobEffectEvents.AllowAdd> ALLOW_ADD = EventFactory.createArrayBacked(
      ServerMobEffectEvents.AllowAdd.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.AllowAdd callback : callbacks) {
            if (!callback.allowAdd(effectInstance, entity, ctx)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerMobEffectEvents.BeforeAdd> BEFORE_ADD = EventFactory.createArrayBacked(
      ServerMobEffectEvents.BeforeAdd.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.BeforeAdd callback : callbacks) {
            callback.beforeAdd(effectInstance, entity, ctx);
         }
      }
   );
   public static final Event<ServerMobEffectEvents.AfterAdd> AFTER_ADD = EventFactory.createArrayBacked(
      ServerMobEffectEvents.AfterAdd.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.AfterAdd callback : callbacks) {
            callback.afterAdd(effectInstance, entity, ctx);
         }
      }
   );
   public static final Event<ServerMobEffectEvents.AllowEarlyRemove> ALLOW_EARLY_REMOVE = EventFactory.createArrayBacked(
      ServerMobEffectEvents.AllowEarlyRemove.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.AllowEarlyRemove callback : callbacks) {
            if (!callback.allowEarlyRemove(effectInstance, entity, ctx)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerMobEffectEvents.BeforeRemove> BEFORE_REMOVE = EventFactory.createArrayBacked(
      ServerMobEffectEvents.BeforeRemove.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.BeforeRemove callback : callbacks) {
            callback.beforeRemove(effectInstance, entity, ctx);
         }
      }
   );
   public static final Event<ServerMobEffectEvents.AfterRemove> AFTER_REMOVE = EventFactory.createArrayBacked(
      ServerMobEffectEvents.AfterRemove.class, callbacks -> (effectInstance, entity, ctx) -> {
         for (ServerMobEffectEvents.AfterRemove callback : callbacks) {
            callback.afterRemove(effectInstance, entity, ctx);
         }
      }
   );

   private ServerMobEffectEvents() {
   }

   static {
      BEFORE_ADD.register(
         (ServerMobEffectEvents.BeforeAdd)(effectInstance, entity, ctx) -> ((MobEffect)effectInstance.getEffect().value())
            .onEffectAdded(effectInstance, entity)
      );
      AFTER_ADD.register(
         (ServerMobEffectEvents.AfterAdd)(effectInstance, entity, ctx) -> ((MobEffect)effectInstance.getEffect().value())
            .onEffectStarted(effectInstance, entity)
      );
      BEFORE_REMOVE.register(
         (ServerMobEffectEvents.BeforeRemove)(effectInstance, entity, ctx) -> ((MobEffect)effectInstance.getEffect().value())
            .onEffectRemoved(effectInstance, entity)
      );
   }

   @FunctionalInterface
   public interface AfterAdd {
      void afterAdd(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }

   @FunctionalInterface
   public interface AfterRemove {
      void afterRemove(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }

   @FunctionalInterface
   public interface AllowAdd {
      boolean allowAdd(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }

   @FunctionalInterface
   public interface AllowEarlyRemove {
      boolean allowEarlyRemove(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }

   @FunctionalInterface
   public interface BeforeAdd {
      void beforeAdd(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }

   @FunctionalInterface
   public interface BeforeRemove {
      void beforeRemove(MobEffectInstance var1, LivingEntity var2, EffectEventContext var3);
   }
}
