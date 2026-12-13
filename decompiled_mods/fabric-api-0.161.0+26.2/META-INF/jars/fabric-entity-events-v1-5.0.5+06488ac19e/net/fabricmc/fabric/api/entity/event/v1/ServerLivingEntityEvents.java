package net.fabricmc.fabric.api.entity.event.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public final class ServerLivingEntityEvents {
   public static final Event<ServerLivingEntityEvents.AllowDamage> ALLOW_DAMAGE = EventFactory.createArrayBacked(
      ServerLivingEntityEvents.AllowDamage.class, callbacks -> (entity, source, amount) -> {
         for (ServerLivingEntityEvents.AllowDamage callback : callbacks) {
            if (!callback.allowDamage(entity, source, amount)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerLivingEntityEvents.AfterDamage> AFTER_DAMAGE = EventFactory.createArrayBacked(
      ServerLivingEntityEvents.AfterDamage.class, callbacks -> (entity, source, baseDamageTaken, damageTaken, blocked) -> {
         for (ServerLivingEntityEvents.AfterDamage callback : callbacks) {
            callback.afterDamage(entity, source, baseDamageTaken, damageTaken, blocked);
         }
      }
   );
   public static final Event<ServerLivingEntityEvents.AllowDeath> ALLOW_DEATH = EventFactory.createArrayBacked(
      ServerLivingEntityEvents.AllowDeath.class, callbacks -> (entity, damageSource, damageAmount) -> {
         for (ServerLivingEntityEvents.AllowDeath callback : callbacks) {
            if (!callback.allowDeath(entity, damageSource, damageAmount)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerLivingEntityEvents.AfterDeath> AFTER_DEATH = EventFactory.createArrayBacked(
      ServerLivingEntityEvents.AfterDeath.class, callbacks -> (entity, damageSource) -> {
         for (ServerLivingEntityEvents.AfterDeath callback : callbacks) {
            callback.afterDeath(entity, damageSource);
         }
      }
   );
   public static final Event<ServerLivingEntityEvents.MobConversion> MOB_CONVERSION = EventFactory.createArrayBacked(
      ServerLivingEntityEvents.MobConversion.class, callbacks -> (previous, converted, keepEquipment) -> {
         for (ServerLivingEntityEvents.MobConversion callback : callbacks) {
            callback.onConversion(previous, converted, keepEquipment);
         }
      }
   );

   private ServerLivingEntityEvents() {
   }

   @FunctionalInterface
   public interface AfterDamage {
      void afterDamage(LivingEntity var1, DamageSource var2, float var3, float var4, boolean var5);
   }

   @FunctionalInterface
   public interface AfterDeath {
      void afterDeath(LivingEntity var1, DamageSource var2);
   }

   @FunctionalInterface
   public interface AllowDamage {
      boolean allowDamage(LivingEntity var1, DamageSource var2, float var3);
   }

   @FunctionalInterface
   public interface AllowDeath {
      boolean allowDeath(LivingEntity var1, DamageSource var2, float var3);
   }

   @FunctionalInterface
   public interface MobConversion {
      void onConversion(Mob var1, Mob var2, ConversionParams var3);
   }
}
