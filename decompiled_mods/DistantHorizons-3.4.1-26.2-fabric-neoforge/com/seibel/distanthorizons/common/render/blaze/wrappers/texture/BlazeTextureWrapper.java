package com.seibel.distanthorizons.common.render.blaze.wrappers.texture;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.seibel.distanthorizons.api.interfaces.render.IDhApiBlazeTextureWrapper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import org.joml.Vector4f;

public class BlazeTextureWrapper implements IDhBlazeTexture, IDhApiBlazeTextureWrapper {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private final String name;
   public final GpuFormat textureFormat;
   private final FilterMode samplerFilterMode;
   private GpuTexture texture = null;
   private GpuTextureView textureView = null;
   private GpuSampler textureSampler = null;
   private final Object[] unsafeReturnArray = new Object[3];
   private int width = -1;
   private int height = -1;
   private final int mipLevelCount;
   private final int maxAnisotropy;
   private final boolean clearColorTextureOnResize;

   public static BlazeTextureWrapper createDepth(String name) {
      return new BlazeTextureWrapper(name, GpuFormat.D32_FLOAT, FilterMode.LINEAR, 1, 1, false);
   }

   public static BlazeTextureWrapper createColor(String name) {
      return new BlazeTextureWrapper(name, GpuFormat.RGBA8_UNORM, FilterMode.LINEAR, 1, 1, false);
   }

   public static BlazeTextureWrapper createTextureAtlas(String name) {
      int mipLevelCount = (int)Math.sqrt(TextureUtil.TEXTURE_WIDTH_AND_HEIGHT);
      return new BlazeTextureWrapper(name, GpuFormat.RGBA8_UNORM, FilterMode.NEAREST, ++mipLevelCount, 1, true);
   }

   private BlazeTextureWrapper(
      String name, GpuFormat textureFormat, FilterMode samplerFilterMode, int mipLevelCount, int maxAnisotropy, boolean clearColorTextureOnResize
   ) {
      this.name = name;
      this.textureFormat = textureFormat;
      this.samplerFilterMode = samplerFilterMode;
      this.mipLevelCount = mipLevelCount;
      this.maxAnisotropy = maxAnisotropy;
      this.clearColorTextureOnResize = clearColorTextureOnResize;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public GpuTexture getTexture() {
      return this.texture;
   }

   @Override
   public GpuTextureView getTextureView() {
      return this.textureView;
   }

   @Override
   public GpuSampler getTextureSampler() {
      return this.textureSampler;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   public boolean isEmpty() {
      return this.texture == null;
   }

   public void writeToTexture(ByteBuffer pixelBuffer, int destinationX, int destinationY, int mipLevel, int width, int height) {
      if (mipLevel >= 0 && mipLevel <= this.mipLevelCount) {
         COMMAND_ENCODER.writeToTexture(this.texture, pixelBuffer, mipLevel, 0, destinationX, destinationY, width, height);
      } else {
         throw new IllegalArgumentException("Invalid mipLevel [" + mipLevel + "], must be >= 0 and < [" + this.mipLevelCount + "].");
      }
   }

   public boolean tryCreateOrResizeToScreenSize() {
      int viewWidth = MC_RENDER.getTargetFramebufferViewportWidth();
      int viewHeight = MC_RENDER.getTargetFramebufferViewportHeight();
      return this.tryCreateOrResize(viewWidth, viewHeight);
   }

   public boolean tryCreateOrResize(int width, int height) {
      boolean textureChanged = this.tryCreateTexture(width, height);
      this.tryCreateSampler();
      return textureChanged;
   }

   private boolean tryCreateTexture(int width, int height) {
      if (this.texture != null && this.width == width && this.height == height) {
         return false;
      }

      if (this.texture != null) {
         this.texture.close();
         this.textureView.close();
      }

      this.width = width;
      this.height = height;
      int usage = 15;
      this.texture = GPU_DEVICE.createTexture(this.name, usage, this.textureFormat, width, height, 1, this.mipLevelCount);
      if (this.clearColorTextureOnResize) {
         this.clearColor(ColorUtil.INVISIBLE);
      }

      this.textureView = GPU_DEVICE.createTextureView(this.texture);
      return true;
   }

   private void tryCreateSampler() {
      if (this.textureSampler == null) {
         this.textureSampler = GPU_DEVICE.createSampler(
            AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, this.samplerFilterMode, this.samplerFilterMode, this.maxAnisotropy, OptionalDouble.empty()
         );
      }
   }

   public void clearColor(int clearArgbColor) {
      if (this.texture != null) {
         Vector4f clearColor = new Vector4f(
            ColorUtil.getRed(clearArgbColor) / 255.0F,
            ColorUtil.getGreen(clearArgbColor) / 255.0F,
            ColorUtil.getBlue(clearArgbColor) / 255.0F,
            ColorUtil.getAlpha(clearArgbColor) / 255.0F
         );
         COMMAND_ENCODER.clearColorTexture(this.texture, clearColor);
      }
   }

   public void clearDepth(float depth) {
      if (this.texture != null) {
         COMMAND_ENCODER.clearDepthTexture(this.texture, depth);
      }
   }

   @Override
   public Object getWrappedMcObject() {
      this.unsafeReturnArray[0] = this.texture;
      this.unsafeReturnArray[1] = this.textureView;
      this.unsafeReturnArray[2] = this.textureSampler;
      return this.unsafeReturnArray;
   }
}
