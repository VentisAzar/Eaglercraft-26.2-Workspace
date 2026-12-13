package com.noxcrew.noxesium.core.fabric.mixin.fix.mouse;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ToggleKeyMapping.class)
public abstract class FixMouseToggleKeys {
   @WrapOperation(
      method = "shouldRestoreStateOnScreenClosed",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants$Key;getType()Lcom/mojang/blaze3d/platform/InputConstants$Type;")
   )
   public Type onResetToggleKeys(Key instance, Operation<Type> original) {
      return Type.KEYSYM;
   }
}
