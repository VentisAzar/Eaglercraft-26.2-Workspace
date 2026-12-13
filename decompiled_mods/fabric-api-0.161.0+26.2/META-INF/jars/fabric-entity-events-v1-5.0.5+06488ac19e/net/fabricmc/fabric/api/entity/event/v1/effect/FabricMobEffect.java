package net.fabricmc.fabric.api.entity.event.v1.effect;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public interface FabricMobEffect {
   default void onEffectAdded(MobEffectInstance effectInstance, LivingEntity entity) {
   }

   default void onEffectStarted(MobEffectInstance effectInstance, LivingEntity entity) {
   }

   default void onEffectRemoved(MobEffectInstance effectInstance, LivingEntity entity) {
   }
}
