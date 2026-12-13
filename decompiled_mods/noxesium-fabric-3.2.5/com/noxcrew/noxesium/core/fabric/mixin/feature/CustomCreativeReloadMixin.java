package com.noxcrew.noxesium.core.fabric.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemDisplayParameters.class)
public class CustomCreativeReloadMixin {
   @ModifyReturnValue(method = "needsUpdate", at = @At("RETURN"))
   public boolean needsUpdate(boolean original) {
      if (original) {
         return true;
      } else if (NoxesiumMod.getInstance().hasCreativeTabChanged) {
         NoxesiumMod.getInstance().hasCreativeTabChanged = false;
         return true;
      } else {
         return false;
      }
   }
}
