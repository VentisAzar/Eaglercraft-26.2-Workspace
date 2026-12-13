package dev.architectury.mixin.fabric.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientRawInputEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MixinMouseHandler {
   @Shadow
   @Final
   private Minecraft minecraft;

   @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z", ordinal = 0))
   private boolean onGuiMouseClicked(Screen instance, double mouseX, double mouseY, double amountX, double amountY, Operation<Boolean> original) {
      Minecraft minecraft = Minecraft.getInstance();
      EventResult result = ClientScreenInputEvent.MOUSE_SCROLLED_PRE
         .invoker()
         .mouseScrolled(minecraft, minecraft.gui.screen(), mouseX, mouseY, amountX, amountY);
      if (result.isPresent()) {
         return true;
      }

      if ((Boolean)original.call(new Object[]{instance, mouseX, mouseY, amountX, amountY})) {
         return true;
      }

      result = ClientScreenInputEvent.MOUSE_SCROLLED_POST.invoker().mouseScrolled(minecraft, minecraft.gui.screen(), mouseX, mouseY, amountX, amountY);
      return result.isPresent();
   }

   @Inject(
      method = "onScroll",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z", ordinal = 0),
      cancellable = true
   )
   public void onRawMouseScrolled(
      long handle, double xOffset, double yOffset, CallbackInfo info, @Local(ordinal = 3) double amountX, @Local(ordinal = 4) double doubleY
   ) {
      if (!info.isCancelled()) {
         EventResult result = ClientRawInputEvent.MOUSE_SCROLLED.invoker().mouseScrolled(this.minecraft, amountX, doubleY);
         if (result.isPresent()) {
            info.cancel();
         }
      }
   }

   @WrapOperation(
      method = "onButton",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z")
   )
   private boolean wrapMouseClicked(Screen screen, MouseButtonEvent buttonEvent, boolean doubleClick, Operation<Boolean> original) {
      EventResult result = ClientScreenInputEvent.MOUSE_CLICKED_PRE
         .invoker()
         .mouseClicked(this.minecraft, this.minecraft.gui.screen(), buttonEvent, doubleClick);
      if (result.isPresent()) {
         return true;
      }

      if ((Boolean)original.call(new Object[]{screen, buttonEvent, doubleClick})) {
         return true;
      }

      result = ClientScreenInputEvent.MOUSE_CLICKED_POST.invoker().mouseClicked(this.minecraft, this.minecraft.gui.screen(), buttonEvent, doubleClick);
      return result.isPresent();
   }

   @Inject(
      method = "onButton",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;overlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0),
      cancellable = true
   )
   public void onRawMouseClicked(long handle, MouseButtonInfo buttonInfo, int action, CallbackInfo info) {
      if (!info.isCancelled()) {
         EventResult result = ClientRawInputEvent.MOUSE_CLICKED_PRE.invoker().mouseClicked(this.minecraft, buttonInfo, action);
         if (result.isPresent()) {
            info.cancel();
         }
      }
   }

   @Inject(method = "onButton", at = @At("RETURN"), cancellable = true)
   public void onRawMouseClickedPost(long handle, MouseButtonInfo buttonInfo, int action, CallbackInfo info) {
      if (handle == this.minecraft.getWindow().handle()) {
         EventResult result = ClientRawInputEvent.MOUSE_CLICKED_POST.invoker().mouseClicked(this.minecraft, buttonInfo, action);
         if (result.isPresent()) {
            info.cancel();
         }
      }
   }

   @WrapOperation(
      method = "onButton",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z")
   )
   private boolean wrapMouseReleased(Screen screen, MouseButtonEvent buttonEvent, Operation<Boolean> original) {
      EventResult result = ClientScreenInputEvent.MOUSE_RELEASED_PRE.invoker().mouseReleased(this.minecraft, this.minecraft.gui.screen(), buttonEvent);
      if (result.isPresent()) {
         return true;
      }

      if ((Boolean)original.call(new Object[]{screen, buttonEvent})) {
         return true;
      }

      result = ClientScreenInputEvent.MOUSE_RELEASED_POST.invoker().mouseReleased(this.minecraft, this.minecraft.gui.screen(), buttonEvent);
      return result.isPresent();
   }

   @WrapOperation(
      method = "handleAccumulatedMovement",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z")
   )
   private boolean wrapMouseDragged(Screen screen, MouseButtonEvent event, double deltaX, double deltaY, Operation<Boolean> original) {
      EventResult result = ClientScreenInputEvent.MOUSE_DRAGGED_PRE.invoker().mouseDragged(this.minecraft, screen, event, deltaX, deltaY);
      if (result.isPresent()) {
         return true;
      } else {
         return original.call(new Object[]{screen, event, deltaX, deltaY})
            ? true
            : ClientScreenInputEvent.MOUSE_DRAGGED_POST.invoker().mouseDragged(Minecraft.getInstance(), screen, event, deltaX, deltaY).isPresent();
      }
   }
}
