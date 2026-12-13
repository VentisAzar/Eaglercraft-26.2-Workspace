package net.fabricmc.fabric.mixin.content.registry.fluid;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.Iterator;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
   public LivingEntityMixin(EntityType<?> type, Level level) {
      super(type, level);
   }

   @ModifyExpressionValue(method = "shouldTravelInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInLava()Z"))
   private boolean isInCustomFluid(boolean original) {
      return original ? true : !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
   }

   @WrapWithCondition(
      method = "travelInFluid",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;travelInLava(Lnet/minecraft/world/phys/Vec3;DZD)V")
   )
   private boolean travelInCustomFluid(LivingEntity instance, Vec3 vec3, double input, boolean baseGravity, double isFalling) {
      Iterator var8 = ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().iterator();
      if (var8.hasNext()) {
         TagKey<Fluid> tagKey = (TagKey<Fluid>)var8.next();
         EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).travelInFluid(tagKey, (LivingEntity)this, vec3, input, baseGravity, isFalling);
         return false;
      } else {
         return true;
      }
   }

   @Inject(method = "travelFlying(Lnet/minecraft/world/phys/Vec3;FFF)V", at = @At("HEAD"), cancellable = true)
   private void travelFlyingInCustomFluid(Vec3 input, float waterSpeed, float lavaSpeed, float airSpeed, CallbackInfo ci) {
      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
         EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).travelFlyingInFluid(tagKey, (LivingEntity)this, input, waterSpeed, lavaSpeed, airSpeed);
         ci.cancel();
      }
   }

   @ModifyExpressionValue(method = "aiStep", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "WATER", field = "Lnet/minecraft/tags/FluidTags;WATER:Lnet/minecraft/tags/TagKey;"),
            @Definition(id = "getFluidHeight", method = "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D")
      }
   )
   @Expression("this.getFluidHeight(WATER)")
   private double tryOtherFluidsForFluidJumping(double original, @Share("fluid") LocalRef<TagKey<Fluid>> fluid) {
      if (original != 0.0) {
         return original;
      } else {
         Iterator var4 = ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().iterator();
         if (var4.hasNext()) {
            TagKey<Fluid> tagKey = (TagKey<Fluid>)var4.next();
            fluid.set(tagKey);
            return this.getFluidHeight(tagKey);
         } else {
            return 0.0;
         }
      }
   }

   @ModifyExpressionValue(
      method = "baseTick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z")
   )
   private boolean customFluidDrowning(boolean original) {
      if (original) {
         return true;
      }

      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
         boolean inFluid = this.isEyeInFluid(tagKey);
         if (inFluid && EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).canDrownInFluid(tagKey, (LivingEntity)this)) {
            return true;
         }
      }

      return false;
   }

   @ModifyExpressionValue(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"))
   private boolean fixDoubleUpdateForCustomFluids(boolean original) {
      return original ? true : !((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids().isEmpty();
   }

   @ModifyExpressionValue(
      method = "aiStep",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInLava()Z"),
      slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getFluidJumpThreshold()D"))
   )
   private boolean jumpInCustomFluid(boolean original, @Share("fluid") LocalRef<TagKey<Fluid>> fluid) {
      return original || fluid.get() != null;
   }

   @ModifyArg(
      method = "aiStep",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInShallowFluid(Lnet/minecraft/tags/TagKey;)Z"),
      slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getFluidJumpThreshold()D"))
   )
   private TagKey<Fluid> swapFluidForShallowCheck(TagKey<Fluid> fluidTagKey, @Share("fluid") LocalRef<TagKey<Fluid>> fluid) {
      TagKey<Fluid> custom = (TagKey<Fluid>)fluid.get();
      return custom != null ? custom : fluidTagKey;
   }

   @ModifyArg(method = "aiStep", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "LAVA", field = "Lnet/minecraft/tags/FluidTags;LAVA:Lnet/minecraft/tags/TagKey;"),
            @Definition(id = "jumpInLiquid", method = "Lnet/minecraft/world/entity/LivingEntity;jumpInLiquid(Lnet/minecraft/tags/TagKey;)V")
      }
   )
   @Expression("this.jumpInLiquid(LAVA)")
   private TagKey<Fluid> swapFluidTag(TagKey<Fluid> fluidTagKey, @Share("fluid") LocalRef<TagKey<Fluid>> fluid) {
      TagKey<Fluid> custom = (TagKey<Fluid>)fluid.get();
      return custom != null ? custom : fluidTagKey;
   }
}
