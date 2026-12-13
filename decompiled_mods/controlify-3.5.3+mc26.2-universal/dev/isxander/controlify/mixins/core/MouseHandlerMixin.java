package dev.isxander.controlify.mixins.core;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Window;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.InputMode;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.utils.MouseMinecraftCallNotifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWDropCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
import org.lwjgl.glfw.GLFWScrollCallbackI;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin implements MouseMinecraftCallNotifier {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private boolean controlify$calledFromMinecraftSetScreen = false;

   @WrapOperation(
      method = "setup",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/InputConstants;setupMouseCallbacks(Lcom/mojang/blaze3d/platform/Window;Lorg/lwjgl/glfw/GLFWCursorPosCallbackI;Lorg/lwjgl/glfw/GLFWMouseButtonCallbackI;Lorg/lwjgl/glfw/GLFWScrollCallbackI;Lorg/lwjgl/glfw/GLFWDropCallbackI;)V"
      )
   )
   private void wrapMouseEvents(
      Window window,
      GLFWCursorPosCallbackI onMoveCallback,
      GLFWMouseButtonCallbackI onPressCallback,
      GLFWScrollCallbackI onScrollCallback,
      GLFWDropCallbackI onDropCallback,
      Operation<Void> operation
   ) {
      operation.call(new Object[]{window, (GLFWCursorPosCallbackI)(w, x, y) -> {
         this.onMouse(w);
         onMoveCallback.invoke(w, x, y);
      }, (GLFWMouseButtonCallbackI)(w, b, a, m) -> {
         this.onMouse(w);
         onPressCallback.invoke(w, b, a, m);
      }, (GLFWScrollCallbackI)(w, dx, dy) -> {
         this.onMouse(w);
         onScrollCallback.invoke(w, dx, dy);
      }, onDropCallback});
   }

   @Unique
   private void onMouse(long window) {
      if (window == this.minecraft.getWindow().handle()) {
         this.minecraft.execute(() -> {
            if (Controlify.instance().currentInputMode() != InputMode.MIXED) {
               Controlify.instance().setInputMode(InputMode.KEYBOARD_MOUSE);
            } else {
               Controlify.instance().showCursorTemporarily();
            }
         });
      }
   }

   @Inject(
      method = "releaseMouse",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;grabOrReleaseMouse(Lcom/mojang/blaze3d/platform/Window;IDD)V")
   )
   private void moveMouseIfNecessary(CallbackInfo ci) {
      if (!this.controlify$calledFromMinecraftSetScreen && ControlifyApi.get().currentInputMode().isController()) {
         Controlify.instance().hideMouse(true, true);
      }
   }

   @Inject(method = "releaseMouse", at = @At("RETURN"))
   private void resetCalledFromMinecraftSetScreen(CallbackInfo ci) {
      this.controlify$calledFromMinecraftSetScreen = false;
   }

   @ModifyExpressionValue(method = "grabMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z"))
   private boolean passWindowActiveCheckIfOOFInputIsOn(boolean isWindowActive) {
      return isWindowActive
         || ControlifyApi.get().currentInputMode().isController() && Controlify.instance().config().getSettings().globalSettings().outOfFocusInput;
   }

   @Override
   public void controlify$imFromMinecraftSetScreen() {
      this.controlify$calledFromMinecraftSetScreen = true;
   }
}
