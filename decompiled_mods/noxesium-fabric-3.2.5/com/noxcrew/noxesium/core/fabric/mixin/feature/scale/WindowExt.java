package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.Window;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.fabric.feature.ScalingExtension;
import com.noxcrew.noxesium.core.feature.GuiElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Window.class)
public abstract class WindowExt implements ScalingExtension {
   @Unique
   private float noxesium$divisor = 1.0F;

   @Override
   public void noxesium$whileRescaled(GuiElement element, Runnable function) {
      NoxesiumConfig config = NoxesiumMod.getInstance().getConfig();
      float old = this.noxesium$divisor;
      this.noxesium$divisor = (float)config.getScale(element);
      function.run();
      this.noxesium$divisor = old;
   }

   @ModifyReturnValue(method = "getGuiScaledWidth", at = @At("TAIL"))
   public int wrapGetWidth(int original) {
      return (int)(original / this.noxesium$divisor);
   }

   @ModifyReturnValue(method = "getGuiScaledHeight", at = @At("TAIL"))
   public int wrapGetHeight(int original) {
      return (int)(original / this.noxesium$divisor);
   }
}
