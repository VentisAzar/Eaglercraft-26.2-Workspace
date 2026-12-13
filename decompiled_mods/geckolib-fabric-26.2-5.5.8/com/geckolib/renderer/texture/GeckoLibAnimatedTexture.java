package com.geckolib.renderer.texture;

import com.geckolib.GeckoLibConstants;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TickableTexture;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

public class GeckoLibAnimatedTexture extends SimpleTexture implements TickableTexture {
   protected final AtomicReference<GeckoLibAnimatedTexture.@Nullable AnimationInfo> animation = new AtomicReference<>();
   protected final AtomicReference<GeckoLibAnimatedTexture.@Nullable AnimationInfo> pendingAnimation = new AtomicReference<>();
   protected volatile boolean hasApplied = false;

   public GeckoLibAnimatedTexture(Identifier location) {
      super(location);
   }

   public boolean isAnimated() {
      return this.animation.get() != null || this.pendingAnimation.get() != null;
   }

   public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
      GeckoLibAnimatedTexture.AnimationInfo stalePending = this.pendingAnimation.getAndSet(null);
      if (stalePending != null) {
         stalePending.close();
      }

      Resource resource = resourceManager.getResourceOrThrow(this.resourceId());
      AnimationMetadataSection animMeta = (AnimationMetadataSection)resource.metadata().getSection(AnimationMetadataSection.TYPE).orElse(null);
      TextureMetadataSection textureMeta = (TextureMetadataSection)resource.metadata().getSection(TextureMetadataSection.TYPE).orElse(null);
      if (animMeta == null && !this.hasApplied) {
         return new TextureContents(MissingTextureAtlasSprite.generateMissingImage(1, 1), textureMeta);
      }

      NativeImage image;
      try (InputStream stream = resource.open()) {
         image = NativeImage.read(stream);
      }

      if (animMeta != null) {
         GeckoLibAnimatedTexture.AnimationInfo animation = this.buildAnimatedTexture(image, animMeta);
         if (animation == null) {
            if (this.hasApplied) {
               return new TextureContents(image, textureMeta);
            }

            image.close();
            return new TextureContents(MissingTextureAtlasSprite.generateMissingImage(1, 1), textureMeta);
         }

         this.pendingAnimation.set(animation);
      }

      return new TextureContents(image, textureMeta);
   }

   public void apply(TextureContents textureContents) {
      GeckoLibAnimatedTexture.AnimationInfo animation = this.pendingAnimation.getAndSet(null);
      GeckoLibAnimatedTexture.AnimationInfo prevAnimation = this.animation.getAndSet(animation);
      AddressMode address = textureContents.clamp() ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT;
      FilterMode filter = textureContents.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
      this.sampler = RenderSystem.getSamplerCache().getSampler(address, address, filter, filter, false);
      this.doLoad(textureContents.image());
      if (animation == null) {
         textureContents.image().close();
      }

      if (prevAnimation != null) {
         prevAnimation.close();
      }

      this.hasApplied = true;
   }

   public void doLoad(NativeImage image) {
      this.releaseTextures();
      GpuDevice gpuDevice = RenderSystem.getDevice();
      Identifier textureId = Objects.requireNonNull(this.resourceId());
      GeckoLibAnimatedTexture.AnimationInfo animation = this.animation.get();
      int width = animation == null ? image.getWidth() : animation.frameBuffer.getWidth();
      int height = animation == null ? image.getHeight() : animation.frameBuffer.getHeight();
      this.texture = gpuDevice.createTexture(textureId::toString, 5, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
      this.textureView = gpuDevice.createTextureView(this.texture);
      if (animation != null) {
         animation.uploadDiscreteFrame(animation.frames.getFirst().index);
      } else {
         this.uploadFrame(gpuDevice, image, width, height, 0, 0, this.texture);
      }
   }

   protected GeckoLibAnimatedTexture.@Nullable AnimationInfo buildAnimatedTexture(NativeImage texture, AnimationMetadataSection animMeta) {
      FrameSize frameSize = animMeta.calculateFrameSize(texture.getWidth(), texture.getHeight());
      int frameWidth = frameSize.width();
      int frameHeight = frameSize.height();
      int frameColumns = texture.getWidth() / frameWidth;
      int frameRows = texture.getHeight() / frameHeight;
      int frames = frameColumns * frameRows;
      int defaultFrameTime = animMeta.defaultFrameTime();
      int frameCount = animMeta.frames().map(List::size).orElse(frames);
      if (frameCount <= 1) {
         return null;
      }

      List<GeckoLibAnimatedTexture.FrameInfo> frameList = new ObjectArrayList(frameCount);
      if (animMeta.frames().isEmpty()) {
         for (int i = 0; i < frames; i++) {
            frameList.add(new GeckoLibAnimatedTexture.FrameInfo(i, defaultFrameTime));
         }
      } else {
         for (AnimationFrame frame : (List)animMeta.frames().get()) {
            frameList.add(new GeckoLibAnimatedTexture.FrameInfo(frame.index(), frame.timeOr(defaultFrameTime)));
         }

         int frameIndex = 0;
         IntSet validFrames = new IntOpenHashSet();

         for (Iterator<GeckoLibAnimatedTexture.FrameInfo> iterator = frameList.iterator(); iterator.hasNext(); frameIndex++) {
            GeckoLibAnimatedTexture.FrameInfo frameInfo = iterator.next();
            boolean validFrame = true;
            if (frameInfo.time <= 0) {
               GeckoLibConstants.LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.resourceId(), frameIndex, frameInfo.time);
               validFrame = false;
            }

            if (frameInfo.index < 0 || frameInfo.index >= frames) {
               GeckoLibConstants.LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.resourceId(), frameIndex, frameInfo.index);
               validFrame = false;
            }

            if (validFrame) {
               validFrames.add(frameInfo.index);
            } else {
               iterator.remove();
            }
         }

         int[] unusedFrames = IntStream.range(0, frames).filter(frame -> !validFrames.contains(frame)).toArray();
         if (unusedFrames.length > 0) {
            GeckoLibConstants.LOGGER.warn("Unused frames in sprite {}: {}", this.resourceId(), Arrays.toString(unusedFrames));
         }
      }

      return new GeckoLibAnimatedTexture.AnimationInfo(texture, List.copyOf(frameList), frameWidth, frameHeight, frameColumns, animMeta.interpolatedFrames());
   }

   protected void uploadFrame(GpuDevice gpuDevice, NativeImage image, int width, int height, int x, int y, GpuTexture gpuTexture) {
      gpuDevice.createCommandEncoder().writeToTexture(gpuTexture, image.getPixelBytes(), 0, 0, x, y, width, height);
   }

   public void tick() {
      GeckoLibAnimatedTexture.AnimationInfo animation = this.animation.get();
      if (animation != null) {
         animation.tick();
      }
   }

   public void close() {
      GeckoLibAnimatedTexture.AnimationInfo animation = this.animation.getAndSet(null);
      GeckoLibAnimatedTexture.AnimationInfo pendingAnimation = this.pendingAnimation.getAndSet(null);
      if (animation != null) {
         animation.close();
      }

      if (pendingAnimation != null) {
         pendingAnimation.close();
      }

      super.close();
   }

   protected class AnimationInfo implements AutoCloseable {
      protected final NativeImage texture;
      protected final NativeImage frameBuffer;
      protected final List<GeckoLibAnimatedTexture.FrameInfo> frames;
      protected final int frameRowSize;
      protected final boolean interpolateFrames;
      int currentFrame;
      int subFrame;

      public AnimationInfo(
         NativeImage texture, List<GeckoLibAnimatedTexture.FrameInfo> frames, int frameWidth, int frameHeight, int frameRowSize, boolean interpolateFrames
      ) {
         this.texture = texture;
         this.frameBuffer = new NativeImage(frameWidth, frameHeight, false);
         this.frames = frames;
         this.frameRowSize = frameRowSize;
         this.interpolateFrames = interpolateFrames;
      }

      int getFrameColumn(int frameIndex) {
         return frameIndex % this.frameRowSize;
      }

      int getFrameRow(int frameIndex) {
         return frameIndex / this.frameRowSize;
      }

      public void tick() {
         this.subFrame++;
         GeckoLibAnimatedTexture.FrameInfo prevFrameInfo = this.frames.get(this.currentFrame);
         if (this.subFrame >= prevFrameInfo.time) {
            this.currentFrame = (this.currentFrame + 1) % this.frames.size();
            this.subFrame = 0;
            int frameIndex = this.frames.get(this.currentFrame).index;
            if (prevFrameInfo.index != frameIndex) {
               this.uploadDiscreteFrame(frameIndex);
            }
         } else if (this.interpolateFrames) {
            this.uploadInterpolatedFrame(this.texture, this.frameBuffer, GeckoLibAnimatedTexture.this.getTexture());
         }
      }

      protected void uploadDiscreteFrame(int frameIndex) {
         int width = this.frameBuffer.getWidth();
         int height = this.frameBuffer.getHeight();
         int frameX = this.getFrameColumn(frameIndex) * width;
         int frameY = this.getFrameRow(frameIndex) * height;
         this.texture.copyRect(this.frameBuffer, frameX, frameY, 0, 0, width, height, false, false);
         GeckoLibAnimatedTexture.this.uploadFrame(RenderSystem.getDevice(), this.frameBuffer, width, height, 0, 0, GeckoLibAnimatedTexture.this.getTexture());
      }

      protected void uploadInterpolatedFrame(NativeImage image, NativeImage frameBuffer, GpuTexture gpuTexture) {
         List<GeckoLibAnimatedTexture.FrameInfo> frames = this.frames;
         GeckoLibAnimatedTexture.FrameInfo currentFrameInfo = frames.get(this.currentFrame);
         int nextFrameIndex = frames.get((this.currentFrame + 1) % frames.size()).index;
         if (currentFrameInfo.index != nextFrameIndex) {
            float partialFrame = (float)this.subFrame / currentFrameInfo.time;
            int width = frameBuffer.getWidth();
            int height = frameBuffer.getHeight();

            for (int pixelY = 0; pixelY < height; pixelY++) {
               for (int pixelX = 0; pixelX < width; pixelX++) {
                  int framePixel = this.getPixel(image, currentFrameInfo.index, pixelX, pixelY, width, height);
                  int nextFramePixel = this.getPixel(image, nextFrameIndex, pixelX, pixelY, width, height);
                  frameBuffer.setPixel(pixelX, pixelY, ARGB.linearLerp(partialFrame, framePixel, nextFramePixel));
               }
            }

            GeckoLibAnimatedTexture.this.uploadFrame(RenderSystem.getDevice(), frameBuffer, width, height, 0, 0, gpuTexture);
         }
      }

      protected int getPixel(NativeImage image, int frameIndex, int x, int y, int frameWidth, int frameHeight) {
         return image.getPixel(x + this.getFrameColumn(frameIndex) * frameWidth, y + this.getFrameRow(frameIndex) * frameHeight);
      }

      @Override
      public void close() {
         this.texture.close();
         this.frameBuffer.close();
      }
   }

   protected record FrameInfo(int index, int time) {
   }
}
