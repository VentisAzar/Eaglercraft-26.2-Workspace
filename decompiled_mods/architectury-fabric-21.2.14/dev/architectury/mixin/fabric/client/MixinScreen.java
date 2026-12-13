package dev.architectury.mixin.fabric.client;

import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.hooks.client.screen.ScreenAccess;
import dev.architectury.impl.ScreenAccessImpl;
import java.util.List;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class MixinScreen {
   @Unique
   private ScreenAccessImpl access;
   @Unique
   private Screen inputDelegate;

   @Shadow
   public abstract List<? extends GuiEventListener> children();

   @Unique
   private ScreenAccess getAccess() {
      if (this.access == null) {
         return this.access = new ScreenAccessImpl((Screen)this);
      }

      this.access.setScreen((Screen)this);
      return this.access;
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"), cancellable = true)
   private void preInit(int width, int height, CallbackInfo ci) {
      if (ClientGuiEvent.INIT_PRE.invoker().init((Screen)this, this.getAccess()).isFalse()) {
         ci.cancel();
      }
   }

   @Inject(method = "init(II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V", shift = Shift.AFTER))
   private void postInit(CallbackInfo ci) {
      ClientGuiEvent.INIT_POST.invoker().init((Screen)this, this.getAccess());
   }

   @Inject(method = "rebuildWidgets", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"), cancellable = true)
   private void preInit2(CallbackInfo ci) {
      if (ClientGuiEvent.INIT_PRE.invoker().init((Screen)this, this.getAccess()).isFalse()) {
         ci.cancel();
      }
   }

   @Inject(method = "rebuildWidgets", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V", shift = Shift.AFTER))
   private void postInit2(CallbackInfo ci) {
      ClientGuiEvent.INIT_POST.invoker().init((Screen)this, this.getAccess());
   }
}
