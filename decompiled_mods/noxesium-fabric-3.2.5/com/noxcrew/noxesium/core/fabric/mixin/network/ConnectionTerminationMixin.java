package com.noxcrew.noxesium.core.fabric.mixin.network;

import com.noxcrew.noxesium.api.network.ConnectionProtocolType;
import com.noxcrew.noxesium.api.network.NoxesiumErrorReason;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.network.FabricNoxesiumClientHandshaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class ConnectionTerminationMixin {
   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("RETURN"))
   private void disconnect(Screen screen, boolean bl, boolean bl2, CallbackInfo ci) {
      FabricNoxesiumClientHandshaker handshaker = NoxesiumMod.getInstance().getHandshaker();
      if (handshaker != null) {
         handshaker.uninitialize(NoxesiumErrorReason.DISCONNECT);
      }

      NoxesiumServerboundNetworking.getInstance().setConfiguredProtocol(ConnectionProtocolType.NONE);
   }
}
