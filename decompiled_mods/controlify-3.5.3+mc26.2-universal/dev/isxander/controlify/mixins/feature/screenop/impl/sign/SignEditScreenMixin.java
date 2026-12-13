package dev.isxander.controlify.mixins.feature.screenop.impl.sign;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SignEditScreen.class)
public class SignEditScreenMixin {
   @ModifyReturnValue(method = "getSignYOffset", at = @At("RETURN"))
   private float modifySignY(float original) {
      return original - this.calculateOverlap();
   }

   @Unique
   private float calculateOverlap() {
      float original = 90.0F;
      float keyboardStart = ((Screen)this).height / 2.0F;
      float signEnd = original + 90.0F;
      return Math.max(0.0F, signEnd - keyboardStart);
   }
}
