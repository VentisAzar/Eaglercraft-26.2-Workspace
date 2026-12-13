package dev.isxander.controlify.mixins.feature.screenop.impl.container;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MerchantScreen.class)
public class MerchantScreenMixin {
   @Unique
   private double accumulatedScroll = 0.0;

   @ModifyExpressionValue(
      method = "mouseScrolled",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;canScroll(I)Z")
   )
   private boolean accumulateScrolling(boolean canScroll, @Local(ordinal = 3, argsOnly = true) double scrollY) {
      if (canScroll) {
         double currentScrollSign = Math.signum(scrollY);
         double accScrollSign = Math.signum(this.accumulatedScroll);
         if (currentScrollSign != accScrollSign) {
            this.accumulatedScroll = scrollY;
         } else {
            this.accumulatedScroll += scrollY;
         }
      }

      return canScroll;
   }

   @ModifyExpressionValue(method = "mouseScrolled", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "clamp", method = "Lnet/minecraft/util/Mth;clamp(III)I"),
            @Definition(id = "scrollOff", field = "Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;scrollOff:I"),
            @Definition(id = "scrollY", local = @Local(ordinal = 3, argsOnly = true, type = double.class))
      }
   )
   @Expression("this.scrollOff = clamp((int) ((double) this.scrollOff - @(scrollY)), ?, ?)")
   private double useAccumulatedScrollField(double scrollY) {
      double prev = this.accumulatedScroll;
      this.accumulatedScroll -= (int)prev;
      return prev;
   }
}
