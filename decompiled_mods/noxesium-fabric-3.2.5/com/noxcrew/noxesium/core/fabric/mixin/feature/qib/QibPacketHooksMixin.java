package com.noxcrew.noxesium.core.fabric.mixin.feature.qib;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class QibPacketHooksMixin {
   @Inject(method = "handleUpdateAttributes", at = @At("RETURN"))
   public void handleUpdateAttributes(ClientboundUpdateAttributesPacket packet, CallbackInfo ci) {
      if (Minecraft.getInstance().player != null) {
         if (packet.getEntityId() == Minecraft.getInstance().player.getId()) {
            Minecraft.getInstance().player.noxesium$updateClientsidePotionEffects();
         }
      }
   }

   @Inject(method = "clearLevel", at = @At("RETURN"))
   public void clearLevel(CallbackInfo ci) {
      this.noxesium$resetEntities();
   }

   @Inject(method = "handleLogin", at = @At("RETURN"))
   public void handleLogin(ClientboundLoginPacket packet, CallbackInfo ci) {
      this.noxesium$resetEntities();
   }

   @Inject(method = "handleRespawn", at = @At("HEAD"))
   public void handleRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
      CommonPlayerSpawnInfo commonplayerspawninfo = packet.commonPlayerSpawnInfo();
      ResourceKey<Level> resourcekey = commonplayerspawninfo.dimension();
      LocalPlayer localplayer = Minecraft.getInstance().player;
      if (localplayer != null) {
         ResourceKey<Level> resourcekey1 = localplayer.level().dimension();
         boolean flag = resourcekey != resourcekey1;
         if (flag) {
            this.noxesium$resetEntities();
         }
      }
   }

   @Unique
   private void noxesium$resetEntities() {
      NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(it -> it.getSpatialTree().clear());
      if (Minecraft.getInstance().player != null) {
         Minecraft.getInstance().player.noxesium$clearClientsidePotionEffects();
      }
   }
}
