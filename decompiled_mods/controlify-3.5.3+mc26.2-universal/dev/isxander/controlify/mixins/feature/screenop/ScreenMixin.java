package dev.isxander.controlify.mixins.feature.screenop;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.screenop.ScreenProcessor;
import dev.isxander.controlify.screenop.ScreenProcessorFactory;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin implements ScreenProcessorProvider {
   @Unique
   private final ScreenProcessor<? super Screen> controlify$processor = ScreenProcessorFactory.createForScreen((Screen)this);

   @Shadow
   public abstract void clearFocus();

   @Override
   public ScreenProcessor<?> screenProcessor() {
      return this.controlify$processor;
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V", shift = Shift.AFTER))
   private void onScreenInitialInit(CallbackInfo ci) {
      ScreenProcessorProvider.provide((Screen)this).onWidgetRebuild();
   }

   @Inject(method = "rebuildWidgets", at = @At("RETURN"))
   private void onScreenInit(CallbackInfo ci) {
      ScreenProcessorProvider.provide((Screen)this).onWidgetRebuild();
   }

   @ModifyExpressionValue(method = "setInitialFocus()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/InputType;isKeyboard()Z"))
   private boolean shouldSetInitialFocus(boolean isKeyboard) {
      return isKeyboard || Controlify.instance().currentInputMode().isController();
   }

   @Inject(method = "setInitialFocus()V", at = @At("HEAD"))
   private void clearFocusBeforeTabbing(CallbackInfo ci) {
      this.clearFocus();
   }
}
