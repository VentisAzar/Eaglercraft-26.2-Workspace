package com.seibel.distanthorizons.neoforge.mixins.client;

import com.mojang.blaze3d.textures.GpuSampler;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkSectionsToRender.class)
public class MixinChunkSectionsToRender {
   @Inject(at = @At("HEAD"), method = "renderGroup", order = 800)
   private void renderDeferredLayerHead(ChunkSectionLayerGroup chunkSectionLayerGroup, GpuSampler gpuSampler, CallbackInfo ci) {
      ClientApi.RENDER_STATE.canRenderOrThrow();
      if (chunkSectionLayerGroup == ChunkSectionLayerGroup.TRANSLUCENT) {
         ClientApi.INSTANCE.renderDeferredLodsForShaders();
      } else if (chunkSectionLayerGroup == ChunkSectionLayerGroup.OPAQUE) {
         ClientApi.INSTANCE.renderLods();
      }
   }
}
