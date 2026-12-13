package net.fabricmc.fabric.mixin.screen;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.impl.client.screen.GuiExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
   @Shadow
   @Final
   public Gui gui;
   @Unique
   private GuiExtensions guiExtensions;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void onInit(CallbackInfo ci) {
      this.guiExtensions = (GuiExtensions)this.gui;
   }

   @Inject(method = "exitWorldAndClose", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;removed()V", shift = Shift.AFTER))
   private void onScreenRemoveBecauseStopping(CallbackInfo ci) {
      ((ScreenEvents.Remove)ScreenEvents.remove(this.gui.screen()).invoker()).onRemove(this.gui.screen());
   }

   @Inject(method = "doWorldLoad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/LevelLoadingScreen;tick()V"))
   private void beforeLoadingScreenTick(CallbackInfo ci) {
      Screen screen = this.gui.screen();
      this.guiExtensions.setTickingScreen(screen);
      ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick(this.guiExtensions.getTickingScreen()).invoker()).beforeTick(this.guiExtensions.getTickingScreen());
   }

   @Inject(method = "doWorldLoad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;renderFrame(Z)V"))
   private void afterLoadingScreenTick(CallbackInfo ci) {
      ((ScreenEvents.AfterTick)ScreenEvents.afterTick(this.guiExtensions.getTickingScreen()).invoker()).afterTick(this.guiExtensions.getTickingScreen());
      this.guiExtensions.setTickingScreen(null);
   }
}
