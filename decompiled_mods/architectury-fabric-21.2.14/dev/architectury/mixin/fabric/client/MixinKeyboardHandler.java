package dev.architectury.mixin.fabric.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientRawInputEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class MixinKeyboardHandler {
   @Shadow
   @Final
   private Minecraft minecraft;

   @WrapOperation(
      method = "keyPress",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z")
   )
   private boolean wrapKeyPressed(Screen screen, KeyEvent keyEvent, Operation<Boolean> original) {
      EventResult result = ClientScreenInputEvent.KEY_PRESSED_PRE.invoker().keyPressed(this.minecraft, screen, keyEvent);
      if (result.isPresent()) {
         return true;
      }

      if ((Boolean)original.call(new Object[]{screen, keyEvent})) {
         return true;
      }

      result = ClientScreenInputEvent.KEY_PRESSED_POST.invoker().keyPressed(this.minecraft, screen, keyEvent);
      return result.isPresent();
   }

   @WrapOperation(
      method = "keyPress",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z")
   )
   private boolean wrapKeyReleased(Screen screen, KeyEvent keyEvent, Operation<Boolean> original) {
      EventResult result = ClientScreenInputEvent.KEY_RELEASED_PRE.invoker().keyReleased(this.minecraft, screen, keyEvent);
      if (result.isPresent()) {
         return true;
      }

      if ((Boolean)original.call(new Object[]{screen, keyEvent})) {
         return true;
      }

      result = ClientScreenInputEvent.KEY_RELEASED_POST.invoker().keyReleased(this.minecraft, screen, keyEvent);
      return result.isPresent();
   }

   @Inject(method = "keyPress", at = @At("RETURN"), cancellable = true)
   public void onRawKey(long handle, int action, KeyEvent keyEvent, CallbackInfo info) {
      if (handle == this.minecraft.getWindow().handle()) {
         EventResult result = ClientRawInputEvent.KEY_PRESSED.invoker().keyPressed(this.minecraft, action, keyEvent);
         if (result.isPresent()) {
            info.cancel();
         }
      }
   }
}
