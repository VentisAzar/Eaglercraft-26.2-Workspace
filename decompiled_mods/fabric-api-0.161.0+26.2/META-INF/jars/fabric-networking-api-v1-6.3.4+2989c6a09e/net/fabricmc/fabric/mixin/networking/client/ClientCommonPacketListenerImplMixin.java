package net.fabricmc.fabric.mixin.networking.client;

import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.api.networking.v1.context.PacketContextProvider;
import net.fabricmc.fabric.impl.networking.PacketListenerExtensions;
import net.fabricmc.fabric.impl.networking.client.ClientConfigurationNetworkAddon;
import net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.RunningOnDifferentThreadException;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin implements PacketListenerExtensions, PacketContextProvider {
   @Shadow
   @Final
   protected Minecraft minecraft;
   @Shadow
   @Final
   protected Connection connection;

   @Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V", at = @At("HEAD"), cancellable = true)
   public void onCustomPayload(ClientboundCustomPayloadPacket packet, CallbackInfo ci) {
      CustomPacketPayload payload = packet.payload();

      try {
         boolean handled;
         if (this.getAddon() instanceof ClientPlayNetworkAddon addon) {
            handled = addon.handle(payload);
         } else {
            if (!(this.getAddon() instanceof ClientConfigurationNetworkAddon addon)) {
               throw new IllegalStateException("Unknown network addon");
            }

            handled = addon.handle(payload);
         }

         if (handled) {
            ci.cancel();
         }
      } catch (RunningOnDifferentThreadException e) {
         this.minecraft.packetProcessor().scheduleIfPossible((ClientCommonPacketListenerImpl)this, packet);
         ci.cancel();
      }
   }

   @Override
   public PacketContext getPacketContext() {
      return this.connection.getPacketContext();
   }
}
