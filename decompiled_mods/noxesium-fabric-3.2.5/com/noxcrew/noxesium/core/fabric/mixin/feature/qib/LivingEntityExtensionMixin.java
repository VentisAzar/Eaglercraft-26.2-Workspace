package com.noxcrew.noxesium.core.fabric.mixin.feature.qib;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.fabric.feature.entity.LivingEntityExtension;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityExtensionMixin implements LivingEntityExtension {
   @Shadow
   protected int autoSpinAttackTicks;
   @Unique
   private int noxesium$tridentCoyoteTime = 0;
   @Unique
   private boolean noxesium$soundQueued = false;
   @Unique
   private Map<Holder<MobEffect>, MobEffectInstance> noxesium$activeEffects = new IdentityHashMap<>();

   @Shadow
   public abstract boolean canBeAffected(MobEffectInstance var1);

   @Shadow
   public abstract AttributeMap getAttributes();

   @Override
   public void noxesium$addClientsidePotionEffect(MobEffectInstance instance) {
      if (this.canBeAffected(instance)) {
         MobEffectInstance mobeffectinstance = this.noxesium$activeEffects.get(instance.getEffect());
         if (mobeffectinstance == null) {
            this.noxesium$activeEffects.put(instance.getEffect(), instance);
            this.noxesium$onEffectAdded(instance);
         } else if (mobeffectinstance.update(instance)) {
            this.noxesium$onEffectUpdated(mobeffectinstance);
         }
      }
   }

   @Override
   public void noxesium$removeClientsidePotionEffect(Holder<MobEffect> effect) {
      if (this.noxesium$activeEffects.remove(effect) != null) {
         this.noxesium$onEffectRemoved(effect);
      }
   }

   @Override
   public void noxesium$updateClientsidePotionEffects() {
      for (MobEffectInstance instance : this.noxesium$activeEffects.values()) {
         ((MobEffect)instance.getEffect().value()).addAttributeModifiers(this.getAttributes(), instance.getAmplifier());
      }
   }

   @Override
   public void noxesium$clearClientsidePotionEffects() {
      HashMap<Holder<MobEffect>, MobEffectInstance> effects = new HashMap<>(this.noxesium$activeEffects);
      this.noxesium$activeEffects.clear();

      for (Holder<MobEffect> entry : effects.keySet()) {
         this.noxesium$onEffectRemoved(entry);
      }
   }

   @Unique
   private void noxesium$onEffectAdded(MobEffectInstance instance) {
      ((MobEffect)instance.getEffect().value()).addAttributeModifiers(this.getAttributes(), instance.getAmplifier());
   }

   @Unique
   private void noxesium$onEffectUpdated(MobEffectInstance instance) {
      MobEffect mobeffect = (MobEffect)instance.getEffect().value();
      mobeffect.removeAttributeModifiers(this.getAttributes());
      mobeffect.addAttributeModifiers(this.getAttributes(), instance.getAmplifier());
   }

   @Unique
   private void noxesium$onEffectRemoved(Holder<MobEffect> instance) {
      ((MobEffect)instance.value()).removeAttributeModifiers(this.getAttributes());
   }

   @Inject(method = "tickEffects", at = @At("HEAD"))
   private void tickEffects(CallbackInfo ci) {
      Iterator<Holder<MobEffect>> iterator = this.noxesium$activeEffects.keySet().iterator();

      while (iterator.hasNext()) {
         Holder<MobEffect> holder = iterator.next();
         MobEffectInstance mobeffectinstance = this.noxesium$activeEffects.get(holder);
         ((MobEffectInstanceExt)mobeffectinstance).getBlendState().tick(mobeffectinstance);
         if (!mobeffectinstance.tickServer(null, (LivingEntity)this, () -> this.noxesium$onEffectUpdated(mobeffectinstance))) {
            iterator.remove();
            this.noxesium$onEffectRemoved(holder);
         }
      }
   }

   @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
   public void hasEffect(Holder<MobEffect> holder, CallbackInfoReturnable<Boolean> cir) {
      if (this.noxesium$activeEffects.containsKey(holder)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "getEffect", at = @At("HEAD"), cancellable = true)
   public void getEffect(Holder<MobEffect> holder, CallbackInfoReturnable<MobEffectInstance> cir) {
      if (this.noxesium$activeEffects.containsKey(holder)) {
         cir.setReturnValue(this.noxesium$activeEffects.get(holder));
      }
   }

   @WrapMethod(method = "getActiveEffects")
   public Collection<MobEffectInstance> getActiveEffects(Operation<Collection<MobEffectInstance>> original) {
      if (!this.noxesium$activeEffects.isEmpty()) {
         ArrayList<MobEffectInstance> combined = new ArrayList<>(this.noxesium$activeEffects.values());
         combined.addAll((Collection<? extends MobEffectInstance>)original.call(new Object[0]));
         return combined;
      } else {
         return (Collection<MobEffectInstance>)original.call(new Object[0]);
      }
   }

   @Override
   public boolean noxesium$hasTridentCoyoteTime() {
      return this.noxesium$tridentCoyoteTime > 0;
   }

   @Override
   public void noxesium$resetTridentCoyoteTime() {
      this.noxesium$tridentCoyoteTime = 0;
   }

   @Override
   public boolean noxesium$hasAutoSpinAttack() {
      return this.autoSpinAttackTicks > 0;
   }

   @Inject(method = "isAutoSpinAttack", at = @At("HEAD"), cancellable = true)
   private void isAutoSpinAttack(CallbackInfoReturnable<Boolean> cir) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_RIPTIDE_TRIDENTS)) {
         if (this == Minecraft.getInstance().player) {
            cir.setReturnValue(this.noxesium$hasAutoSpinAttack());
         }
      }
   }

   @Inject(method = "baseTick", at = @At("TAIL"))
   private void onTick(CallbackInfo ci) {
      if (GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.CLIENT_AUTHORITATIVE_RIPTIDE_TRIDENTS)) {
         LivingEntity entity = (LivingEntity)this;
         if (entity instanceof Player player) {
            if (player != Minecraft.getInstance().player) {
               return;
            }

            if (player.isInWaterOrRain()) {
               this.noxesium$tridentCoyoteTime = (Integer)GameComponents.getInstance()
                  .noxesium$getComponentOr(CommonGameComponentTypes.RIPTIDE_COYOTE_TIME, () -> 5);
            } else if (this.noxesium$tridentCoyoteTime > 0) {
               this.noxesium$tridentCoyoteTime--;
            }

            ItemStack useItem = entity.getUseItem();
            if (useItem.isEmpty() || useItem.getItem() != Items.TRIDENT) {
               this.noxesium$soundQueued = false;
               return;
            }

            float spinAttack = EnchantmentHelper.getTridentSpinAttackStrength(useItem, player);
            if (spinAttack <= 0.0F || noxesium$isTooDamagedToUse(useItem)) {
               this.noxesium$soundQueued = false;
               return;
            }

            int remaining = entity.getUseItemRemainingTicks();
            int duration = useItem.getUseDuration(entity) - remaining;
            if (duration == 9 || this.noxesium$soundQueued) {
               if (!player.isInWaterOrRain()) {
                  this.noxesium$soundQueued = true;
                  return;
               }

               player.level()
                  .playLocalSound(
                     player,
                     SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("noxesium", "trident.ready_indicator")),
                     SoundSource.PLAYERS,
                     1.0F,
                     1.0F
                  );
            }

            this.noxesium$soundQueued = false;
         }
      }
   }

   @Unique
   private static boolean noxesium$isTooDamagedToUse(ItemStack item) {
      return item.getDamageValue() >= item.getMaxDamage() - 1;
   }
}
