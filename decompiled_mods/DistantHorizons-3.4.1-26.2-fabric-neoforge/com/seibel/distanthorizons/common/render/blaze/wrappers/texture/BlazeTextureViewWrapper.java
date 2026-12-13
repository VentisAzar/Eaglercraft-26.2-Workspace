package com.seibel.distanthorizons.common.render.blaze.wrappers.texture;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import java.util.OptionalDouble;

public class BlazeTextureViewWrapper implements IDhBlazeTexture {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private GpuTextureView textureView = null;
   private GpuSampler textureSampler = null;

   @Override
   public GpuTextureView getTextureView() {
      return this.textureView;
   }

   @Override
   public GpuSampler getTextureSampler() {
      return this.textureSampler;
   }

   public void tryWrap(GpuTexture texture) {
      this.tryRecreateTextureView(texture);
      this.tryCreateSampler();
   }

   private void tryRecreateTextureView(GpuTexture texture) {
      if (this.textureView == null || this.textureView.texture() != texture) {
         if (this.textureView != null) {
            this.textureView.close();
         }

         this.textureView = GPU_DEVICE.createTextureView(texture);
      }
   }

   private void tryCreateSampler() {
      if (this.textureSampler == null) {
         this.textureSampler = GPU_DEVICE.createSampler(
            AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, 1, OptionalDouble.empty()
         );
      }
   }
}
