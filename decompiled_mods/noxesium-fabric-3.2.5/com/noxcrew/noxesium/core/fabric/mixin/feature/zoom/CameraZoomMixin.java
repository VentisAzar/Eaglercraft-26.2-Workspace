package com.noxcrew.noxesium.core.fabric.mixin.feature.zoom;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.core.fabric.feature.ZoomModule;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public class CameraZoomMixin {
   @WrapOperation(method = "calculateFov", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;modifyFovBasedOnDeathOrFluid(FF)F"))
   private float getCurrentFov(Camera instance, float partialTicks, float fov, Operation<Float> original) {
      ZoomModule zoomModule = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
      if (zoomModule != null && zoomModule.isRegistered()) {
         Double override = zoomModule.getFov(partialTicks);
         return (Float)original.call(new Object[]{instance, partialTicks, override == null ? fov : override.floatValue()});
      } else {
         return (Float)original.call(new Object[]{instance, partialTicks, fov});
      }
   }

   @ModifyReturnValue(method = "calculateFov", at = @At("RETURN"))
   private float applyZoomToFov(float original, float tickDelta) {
      ZoomModule zoomModule = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
      return zoomModule != null && zoomModule.isRegistered() ? original * zoomModule.getZoom(tickDelta) : original;
   }

   @ModifyReturnValue(method = "calculateHudFov", at = @At("RETURN"))
   private float applyZoomToHudFov(float original, float tickDelta) {
      ZoomModule zoomModule = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
      return zoomModule != null && zoomModule.isRegistered() && !zoomModule.isKeepHandStationary() ? original * zoomModule.getZoom(tickDelta) : original;
   }
}
