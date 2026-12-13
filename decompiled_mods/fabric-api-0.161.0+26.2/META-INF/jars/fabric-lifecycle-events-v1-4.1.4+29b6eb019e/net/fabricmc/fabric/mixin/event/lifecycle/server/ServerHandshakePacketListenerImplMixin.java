package net.fabricmc.fabric.mixin.event.lifecycle.server;

import net.fabricmc.fabric.impl.event.lifecycle.MinecraftServerHooks;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerHandshakePacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerHandshakePacketListenerImpl.class)
public abstract class ServerHandshakePacketListenerImplMixin {
   @Unique
   private static final Component STARTUP_DISCONNET_REASON = Component.literal("Server is still starting!");
   @Shadow
   @Final
   private Connection connection;
   @Shadow
   @Final
   private MinecraftServer server;
   @Unique
   private boolean hasBecomeReady = false;

   @Inject(method = "handleIntention", at = @At("HEAD"), cancellable = true)
   private void rejectConnectionsDuringStartup(ClientIntentionPacket packet, CallbackInfo ci) {
      if (!this.hasBecomeReady) {
         if (this.server.isDedicatedServer() && !this.connection.isMemoryConnection() && !((MinecraftServerHooks)this.server).fabric$isStartupReady()) {
            this.connection.disconnect(STARTUP_DISCONNET_REASON);
            ci.cancel();
         } else {
            this.hasBecomeReady = true;
         }
      }
   }
}
