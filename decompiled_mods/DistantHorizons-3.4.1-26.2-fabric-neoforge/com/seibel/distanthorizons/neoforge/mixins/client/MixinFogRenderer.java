package com.seibel.distanthorizons.neoforge.mixins.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seibel.distanthorizons.common.commonMixins.MixinVanillaFogCommon;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
   @Unique
   private static final float A_REALLY_REALLY_BIG_VALUE = 4.206942E14F;
   @Unique
   private static final float A_EVEN_LARGER_VALUE = 4.206942E19F;

   @Unique
   private static void unused() {
      boolean cancelFog = MixinVanillaFogCommon.cancelFog();
      if (cancelFog) {
         ClientApi.RENDER_STATE.vanillaFogEnabled = false;
      } else {
         ClientApi.RENDER_STATE.vanillaFogEnabled = true;
      }
   }

   @WrapOperation(method = "setupFog", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/fog/FogData;renderDistanceEnd:F", opcode = 181))
   private void onSetRenderDistanceEnd(FogData instance, float value, Operation<Void> original) {
      if (MixinVanillaFogCommon.cancelFog()) {
         instance.environmentalStart = 4.206942E14F;
         instance.environmentalEnd = 4.206942E19F;
         instance.renderDistanceStart = 4.206942E14F;
         instance.renderDistanceEnd = 4.206942E19F;
         ClientApi.RENDER_STATE.vanillaFogEnabled = false;
      } else {
         ClientApi.RENDER_STATE.vanillaFogEnabled = true;
      }

      original.call(new Object[]{instance, value});
   }
}
