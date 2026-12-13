package com.ishland.c2me.client.uncapvd.mixin;

import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.client.uncapvd.common.ClientExtNetworking;
import com.ishland.c2me.client.uncapvd.common.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.OptionInstance.IntRange;
import net.minecraft.server.level.ClientInformation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class MixinGameOptions {
   @Shadow
   @Final
   private OptionInstance<Integer> renderDistance;
   @Shadow
   protected Minecraft minecraft;

   @Shadow
   public abstract ClientInformation buildPlayerInformation();

   @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V", shift = Shift.BEFORE))
   private void onInit(CallbackInfo ci) {
      IntRange callbacks = new IntRange(2, Config.maxViewDistance);
      ((ISimpleOption)this.renderDistance).setCallbacks(callbacks);
      ((ISimpleOption)this.renderDistance).setCodec(callbacks.codec());
   }

   @Inject(method = "broadcastOptions", at = @At("HEAD"))
   private void beforeSendSettings(CallbackInfo ci) {
      if (Config.enableExtRenderDistanceProtocol) {
         if (ModStatuses.fabric_networking_api_v1) {
            ClientExtNetworking.sendViewDistance(this.buildPlayerInformation().viewDistance());
         }
      }
   }
}
