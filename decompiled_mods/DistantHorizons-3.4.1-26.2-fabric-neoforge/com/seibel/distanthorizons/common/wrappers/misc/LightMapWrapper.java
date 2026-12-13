package com.seibel.distanthorizons.common.wrappers.misc;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.textures.GpuTexture;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.BlazeTextureViewWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftGLWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.ILightMapWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IRpleAccessor;

public class LightMapWrapper implements ILightMapWrapper {
   private static final MinecraftGLWrapper GLMC = MinecraftGLWrapper.INSTANCE;
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IRpleAccessor RPLE_ACCESSOR = ModAccessorInjector.INSTANCE.get(IRpleAccessor.class);
   public static final int GL_DH_BOUND_INDEX = 0;
   public static final int GL_IRIS_BOUND_INDEX = 2;
   private int textureId = 0;
   private GpuTexture gpuTexture = null;
   private final BlazeTextureViewWrapper lightmapTextureWrapper = new BlazeTextureViewWrapper();

   public void uploadLightmap(NativeImage image) {
      throw new UnsupportedOperationException("setLightmapId should be used for MC versions after 1.21.3");
   }

   private void createLightmap(NativeImage image) {
      throw new UnsupportedOperationException("setLightmapId should be used for MC versions after 1.21.3");
   }

   public void setLightmapId(int minecraftLightmapTextureId) {
      this.textureId = minecraftLightmapTextureId;
   }

   public void setLightmapGpuTexture(GpuTexture gpuTexture) {
      this.gpuTexture = gpuTexture;
      this.lightmapTextureWrapper.tryWrap(this.gpuTexture);
   }

   public BlazeTextureViewWrapper getTextureViewWrapper() {
      return this.lightmapTextureWrapper;
   }

   public int getOpenGlId() {
      return this.textureId;
   }
}
