package com.noxcrew.noxesium.core.fabric.feature.entity;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public interface LivingEntityExtension {
   default void noxesium$addClientsidePotionEffect(MobEffectInstance instance) {
   }

   default void noxesium$removeClientsidePotionEffect(Holder<MobEffect> effect) {
   }

   default void noxesium$updateClientsidePotionEffects() {
   }

   default void noxesium$clearClientsidePotionEffects() {
   }

   default boolean noxesium$hasTridentCoyoteTime() {
      return false;
   }

   default void noxesium$resetTridentCoyoteTime() {
   }

   default boolean noxesium$hasAutoSpinAttack() {
      return false;
   }
}
