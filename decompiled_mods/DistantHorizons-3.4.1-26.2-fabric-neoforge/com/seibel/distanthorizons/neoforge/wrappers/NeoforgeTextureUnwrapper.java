package com.seibel.distanthorizons.neoforge.wrappers;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.GpuTexture;

public class NeoforgeTextureUnwrapper {
   public static int getGlTextureIdFromGpuTexture(GpuTexture gpuTexture) throws ClassCastException {
      GlTexture glTexture = (GlTexture)gpuTexture;
      return glTexture.glId();
   }
}
