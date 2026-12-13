package net.fabricmc.fabric.mixin.content.registry.client.fluid;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
   private boolean handleCustomDownSwimmableFluids(boolean original) {
      if (original) {
         return true;
      }

      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
         if (EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).canMoveDownInFluid(tagKey, (Entity)this)) {
            return true;
         }
      }

      return false;
   }

   @ModifyExpressionValue(method = "shouldStopSwimSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
   private boolean handleCustomSwimming(boolean original) {
      if (original) {
         return true;
      }

      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
         if (EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).canSwimInFluid(tagKey, (Entity)this)) {
            return true;
         }
      }

      return false;
   }

   @ModifyExpressionValue(method = "isSprintingPossible", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInShallowWater()Z"))
   private boolean preventSprintingInFluid(boolean original) {
      if (original) {
         return true;
      }

      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
         if (!EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).canSprintInFluid(tagKey, (LivingEntity)this)) {
            return true;
         }
      }

      return false;
   }
}
