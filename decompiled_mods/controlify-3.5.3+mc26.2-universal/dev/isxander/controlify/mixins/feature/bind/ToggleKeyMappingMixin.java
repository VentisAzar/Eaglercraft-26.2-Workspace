package dev.isxander.controlify.mixins.feature.bind;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.bindings.KeyMappingHandle;
import dev.isxander.controlify.controller.ControllerEntity;
import java.util.function.BooleanSupplier;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin extends KeyMappingMixin implements KeyMappingHandle {
   @Unique
   private BooleanSupplier controlifyToggleSupplier = () -> false;

   @Shadow
   public abstract void setDown(boolean value);

   @Override
   public void controlify$setPressed(boolean isDown) {
      if (isDown) {
         this.incClickCount();
      }

      this.setDown(isDown);
   }

   @ModifyExpressionValue(method = "setDown", at = @At(value = "INVOKE", target = "Ljava/util/function/BooleanSupplier;getAsBoolean()Z"))
   private boolean modifyToggleMode(boolean vanillaToggleMode) {
      return Controlify.instance().currentInputMode().isController() ? this.controlifyToggleSupplier.getAsBoolean() : vanillaToggleMode;
   }

   @Override
   public void controlify$addToggleCondition(ControllerEntity controller, BooleanSupplier condition) {
      BooleanSupplier oldCondition = this.controlifyToggleSupplier;
      this.controlifyToggleSupplier = () -> {
         boolean thisToggle = condition.getAsBoolean()
            && Controlify.instance().currentInputMode().isController()
            && Controlify.instance().getCurrentController().map(current -> controller == current).orElse(false);
         return oldCondition.getAsBoolean() || thisToggle;
      };
   }
}
