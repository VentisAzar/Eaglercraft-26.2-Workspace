package com.seibel.distanthorizons.neoforge.mixins.client;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.GpuTexture;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftRenderWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Lightmap.class)
public class MixinLightTexture {
   @Shadow
   @Final
   private GpuTexture texture;
   @Unique
   private MinecraftRenderWrapper renderWrapper = null;

   @Inject(method = "render(Lnet/minecraft/client/renderer/state/LightmapRenderState;)V", at = @At("RETURN"))
   public void render(LightmapRenderState renderState, CallbackInfo ci) {
      if (this.renderWrapper == null) {
         this.renderWrapper = (MinecraftRenderWrapper)SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
      }

      IMinecraftRenderWrapper mcRender = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
      if (mcRender.getMcRenderingApi() == EDhApiRenderingApi.OPEN_GL) {
         GlTexture glTexture = (GlTexture)this.texture;
         this.renderWrapper.setLightmapId(glTexture.glId());
      }

      this.renderWrapper.setLightmapGpuTexture(this.texture);
   }
}
