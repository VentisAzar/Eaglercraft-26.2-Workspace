package com.noxcrew.noxesium.core.fabric.mixin.feature.config;

import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.feature.qib.SpatialDebuggingRenderer;
import java.util.List;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
   @Shadow
   @Final
   private List<SimpleDebugRenderer> renderers;
   @Unique
   private final SimpleDebugRenderer noxesium$spatialDebugRenderer = new SpatialDebuggingRenderer();

   @Inject(method = "refreshRendererList", at = @At("RETURN"))
   public void render(CallbackInfo ci) {
      if (NoxesiumMod.getInstance().getConfig().showQibSystemDebugging()) {
         this.renderers.add(this.noxesium$spatialDebugRenderer);
      }
   }
}
