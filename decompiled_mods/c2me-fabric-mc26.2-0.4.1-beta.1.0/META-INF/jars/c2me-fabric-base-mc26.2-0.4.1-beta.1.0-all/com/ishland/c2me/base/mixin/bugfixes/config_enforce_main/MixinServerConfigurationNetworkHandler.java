package com.ishland.c2me.base.mixin.bugfixes.config_enforce_main;

import net.minecraft.network.Connection;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerConfigurationPacketListenerImpl.class)
public abstract class MixinServerConfigurationNetworkHandler
   extends ServerCommonPacketListenerImpl
   implements ServerConfigurationPacketListener,
   TickablePacketListener {
   public MixinServerConfigurationNetworkHandler(MinecraftServer server, Connection connection, CommonListenerCookie clientData) {
      super(server, connection, clientData);
   }

   @Inject(method = "handleResourcePackResponse", at = @At("HEAD"))
   private void onResourcePackStatus(ServerboundResourcePackPacket packet, CallbackInfo ci) {
      PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor());
   }

   @Inject(method = "handleAcceptCodeOfConduct", at = @At("HEAD"))
   private void onAcceptCodeOfConduct(ServerboundAcceptCodeOfConductPacket packet, CallbackInfo ci) {
      PacketUtils.ensureRunningOnSameThread(packet, this, this.server.packetProcessor());
   }
}
