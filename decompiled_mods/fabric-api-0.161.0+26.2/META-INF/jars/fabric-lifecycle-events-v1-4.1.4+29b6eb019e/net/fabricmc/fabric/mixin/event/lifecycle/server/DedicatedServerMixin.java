package net.fabricmc.fabric.mixin.event.lifecycle.server;

import net.fabricmc.fabric.mixin.event.lifecycle.MinecraftServerMixin;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.notifications.NotificationManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DedicatedServer.class)
public abstract class DedicatedServerMixin extends MinecraftServerMixin {
   @Redirect(method = "initServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/notifications/NotificationManager;serverStarted()V"))
   private void deferServerStartedNotification(NotificationManager instance) {
   }

   @Unique
   @Override
   public void afterServerStartedEvent() {
      super.afterServerStartedEvent();
      this.notificationManager().serverStarted();
   }
}
