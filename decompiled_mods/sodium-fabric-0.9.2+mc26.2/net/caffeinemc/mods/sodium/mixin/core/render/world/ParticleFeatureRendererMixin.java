package net.caffeinemc.mods.sodium.mixin.core.render.world;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer;
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer.Submit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuadParticleFeatureRenderer.class)
public abstract class ParticleFeatureRendererMixin {
   @Inject(
      method = "executeGroup",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;bindDefaultUniforms(Lcom/mojang/blaze3d/systems/RenderPass;)V")
   )
   private void sodium$bindDefaultUniforms(
      FeatureFrameContext context, int groupIndex, List<Submit> submits, boolean strictlyOrdered, CallbackInfo ci, @Local RenderPass renderPass
   ) {
      GpuBuffer globalUniform = RenderSystem.getGlobalSettingsUniform();
      if (globalUniform != null) {
         renderPass.setUniform("Globals", globalUniform);
      }

      GpuBufferSlice shaderLights = RenderSystem.getShaderLights();
      if (shaderLights != null) {
         renderPass.setUniform("Lighting", shaderLights);
      }
   }
}
