package net.fabricmc.fabric.mixin.content.registry.fluid;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBoat.class)
public class AbstractBoatMixin {
   @WrapOperation(
      method = {"checkInWater", "isUnderwater"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z")
   )
   private boolean customFluidSupport(FluidState instance, TagKey<Fluid> water, Operation<Boolean> original) {
      for (TagKey<Fluid> tagKey : EntityFluidInteractionRegistryImpl.getTrackedFluids()) {
         if (instance.is(tagKey) && EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).canSupportBoat(tagKey, (Entity)this)) {
            return true;
         }
      }

      return (Boolean)original.call(new Object[]{instance, water});
   }
}
