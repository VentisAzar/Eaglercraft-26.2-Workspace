package net.fabricmc.fabric.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
   @WrapOperation(
      method = "keyPress",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z")
   )
   private boolean invokeKeyPressedEvents(Screen screen, KeyEvent event, Operation<Boolean> operation) {
      if (screen != null) {
         if (!((ScreenKeyboardEvents.AllowKeyPress)ScreenKeyboardEvents.allowKeyPress(screen).invoker()).allowKeyPress(screen, event)) {
            return true;
         }

         ((ScreenKeyboardEvents.BeforeKeyPress)ScreenKeyboardEvents.beforeKeyPress(screen).invoker()).beforeKeyPress(screen, event);
      }

      boolean result = (Boolean)operation.call(new Object[]{screen, event});
      if (screen != null) {
         ((ScreenKeyboardEvents.AfterKeyPress)ScreenKeyboardEvents.afterKeyPress(screen).invoker()).afterKeyPress(screen, event);
      }

      return result;
   }

   @WrapOperation(
      method = "keyPress",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyReleased(Lnet/minecraft/client/input/KeyEvent;)Z")
   )
   private boolean invokeKeyReleasedEvents(Screen screen, KeyEvent event, Operation<Boolean> operation) {
      if (screen != null) {
         if (!((ScreenKeyboardEvents.AllowKeyRelease)ScreenKeyboardEvents.allowKeyRelease(screen).invoker()).allowKeyRelease(screen, event)) {
            return true;
         }

         ((ScreenKeyboardEvents.BeforeKeyRelease)ScreenKeyboardEvents.beforeKeyRelease(screen).invoker()).beforeKeyRelease(screen, event);
      }

      boolean result = (Boolean)operation.call(new Object[]{screen, event});
      if (screen != null) {
         ((ScreenKeyboardEvents.AfterKeyRelease)ScreenKeyboardEvents.afterKeyRelease(screen).invoker()).afterKeyRelease(screen, event);
      }

      return result;
   }

   @WrapOperation(
      method = "charTyped",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;charTyped(Lnet/minecraft/client/input/CharacterEvent;)Z")
   )
   private boolean invokeCharTypedEvents(Screen screen, CharacterEvent event, Operation<Boolean> operation) {
      if (screen != null) {
         if (!((ScreenKeyboardEvents.AllowCharType)ScreenKeyboardEvents.allowCharType(screen).invoker()).allowCharType(screen, event)) {
            return true;
         }

         ((ScreenKeyboardEvents.BeforeCharType)ScreenKeyboardEvents.beforeCharType(screen).invoker()).beforeCharType(screen, event);
      }

      boolean result = (Boolean)operation.call(new Object[]{screen, event});
      if (screen != null) {
         ((ScreenKeyboardEvents.AfterCharType)ScreenKeyboardEvents.afterCharType(screen).invoker()).afterCharType(screen, event);
      }

      return result;
   }
}
