package net.fabricmc.fabric.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.impl.client.screen.GuiExtensions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin implements GuiExtensions {
   @Unique
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-screen-api-v1");
   @Unique
   private static final boolean DEBUG_SCREEN = FabricLoader.getInstance().isDevelopmentEnvironment() || Boolean.getBoolean("fabric.debugScreen");
   @Shadow
   private @Nullable Screen screen;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private Screen tickingScreen;

   @Inject(method = "setScreen", at = @At("HEAD"))
   private void checkThreadOnDev(@Nullable Screen screen, CallbackInfo ci) {
      Thread currentThread = Thread.currentThread();
      if (DEBUG_SCREEN && currentThread != this.minecraft.getRunningThread()) {
         LOGGER.error(
            "Attempted to set screen to \"{}\" outside the render thread (\"{}\"). This will likely follow a crash! Make sure to call setScreen on the render thread.",
            screen,
            currentThread.getName()
         );
      }
   }

   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;removed()V", shift = Shift.AFTER))
   private void onScreenRemove(@Nullable Screen screen, CallbackInfo ci) {
      ((ScreenEvents.Remove)ScreenEvents.remove(this.screen).invoker()).onRemove(this.screen);
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;tick()V"))
   private void beforeScreenTick(CallbackInfo ci) {
      this.tickingScreen = this.screen;
      ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick(this.tickingScreen).invoker()).beforeTick(this.tickingScreen);
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;tick()V", shift = Shift.AFTER))
   private void afterScreenTick(CallbackInfo ci) {
      ((ScreenEvents.AfterTick)ScreenEvents.afterTick(this.tickingScreen).invoker()).afterTick(this.tickingScreen);
      this.tickingScreen = null;
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
      )
   )
   private void onExtractGui(Screen currentScreen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta, Operation<Void> operation) {
      ((ScreenEvents.BeforeExtract)ScreenEvents.beforeExtract(currentScreen).invoker()).beforeExtract(currentScreen, graphics, mouseX, mouseY, tickDelta);
      operation.call(new Object[]{currentScreen, graphics, mouseX, mouseY, tickDelta});
      ((ScreenEvents.AfterExtract)ScreenEvents.afterExtract(currentScreen).invoker()).afterExtract(currentScreen, graphics, mouseX, mouseY, tickDelta);
   }

   @Override
   public @Nullable Screen getTickingScreen() {
      return this.tickingScreen;
   }

   @Override
   public void setTickingScreen(@Nullable Screen screen) {
      this.tickingScreen = screen;
   }
}
