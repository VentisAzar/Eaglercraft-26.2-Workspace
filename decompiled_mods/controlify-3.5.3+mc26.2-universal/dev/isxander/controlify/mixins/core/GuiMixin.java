package dev.isxander.controlify.mixins.core;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.utils.InitialScreenRegistryDuck;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.utils.MouseMinecraftCallNotifier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin implements InitialScreenRegistryDuck {
   @Unique
   private final List<Function<Runnable, Screen>> initialScreenCallbacks = new ArrayList<>();
   @Unique
   private boolean initialScreensHappened = false;

   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MouseHandler;releaseMouse()V"))
   private void notifyInjectionToNotRun(Screen screen, CallbackInfo ci) {
      ((MouseMinecraftCallNotifier)Minecraft.getInstance().mouseHandler).controlify$imFromMinecraftSetScreen();
   }

   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(II)V", shift = Shift.AFTER))
   private void hideMouseAfterRelease(Screen screen, CallbackInfo ci) {
      if (ControlifyApi.get().currentInputMode().isController()) {
         Controlify.instance().hideMouse(true, true);
      }
   }

   @WrapMethod(method = "addInitialScreens")
   private boolean injectCustomInitialScreens(List<Function<Runnable, Screen>> screens, Operation<Boolean> original) {
      boolean result = (Boolean)original.call(new Object[]{screens});
      screens.addAll(this.initialScreenCallbacks);
      this.initialScreensHappened = true;
      return result;
   }

   @Override
   public void controlify$registerInitialScreen(Function<Runnable, Screen> screenFactory) {
      if (this.initialScreensHappened) {
         Screen lastScreen = MinecraftUtil.getScreen();
         MinecraftUtil.setScreen(screenFactory.apply(() -> MinecraftUtil.setScreen(lastScreen)));
      } else {
         this.initialScreenCallbacks.add(screenFactory);
      }
   }
}
