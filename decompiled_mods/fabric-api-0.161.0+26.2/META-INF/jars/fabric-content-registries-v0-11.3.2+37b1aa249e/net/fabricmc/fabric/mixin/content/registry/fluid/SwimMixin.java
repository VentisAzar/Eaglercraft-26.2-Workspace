package net.fabricmc.fabric.mixin.content.registry.fluid;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Swim.class)
public class SwimMixin {
   @ModifyReturnValue(method = "shouldSwim", at = @At("RETURN"))
   private static boolean floatInCustomFluids(boolean original, @Local(argsOnly = true) Mob mob) {
      if (original) {
         return true;
      }

      for (TagKey<Fluid> tagKey : ((InternalEntityFluidExtension)mob).fabric_api$getTouchedCustomFluids()) {
         if (EntityFluidInteractionRegistryImpl.getFluidBehavior(tagKey).shouldTryFloatingInFluid(tagKey, mob)) {
            return true;
         }
      }

      return false;
   }
}
