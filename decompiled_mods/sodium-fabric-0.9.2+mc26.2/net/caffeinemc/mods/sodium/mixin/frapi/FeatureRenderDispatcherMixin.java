package net.caffeinemc.mods.sodium.mixin.frapi;

import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedBlockModelFeatureRenderer;
import net.caffeinemc.mods.sodium.client.render.frapi.render.ExtendedItemFeatureRenderer;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FeatureRenderDispatcher.class)
abstract class FeatureRenderDispatcherMixin {
   @Shadow
   @Final
   private FeatureRendererMap featureRenderers;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void registerExtendedFeatureRenderers(CallbackInfo ci) {
      this.featureRenderers.put(ExtendedBlockModelSubmit.TYPE, new ExtendedBlockModelFeatureRenderer());
      this.featureRenderers.put(ExtendedItemSubmit.TYPE, new ExtendedItemFeatureRenderer());
   }
}
