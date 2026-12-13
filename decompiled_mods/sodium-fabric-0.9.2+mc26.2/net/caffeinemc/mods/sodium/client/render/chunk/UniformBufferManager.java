package net.caffeinemc.mods.sodium.client.render.chunk;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.gpu.GPULimits;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.caffeinemc.mods.sodium.mixin.core.render.texture.TextureAtlasAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicUniformStorage;
import net.minecraft.client.renderer.DynamicUniformStorage.DynamicUniform;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class UniformBufferManager {
   private static final int GLOBAL_UNIFORM_SIZE = 256;
   private static final int INITIAL_GLOBAL_UNIFORM_CAPACITY = 8;
   private static final int TIME_BUFFER_SIZE_PER_REGION = 1024;
   private final DynamicUniformStorage<UniformBufferManager.GlobalUniforms> uniformStorage;
   private GpuBufferSlice uniformData;
   private GpuBuffer sectionTimeInfo;
   private MappedView sectionTimeInfoMap;
   private boolean hasUpdatedThisFrame = false;
   private static final ByteBuffer INVALID = MemoryUtil.memAlloc(1024);

   public UniformBufferManager(ClientLevel level, int renderDistance) {
      int renderDistanceDiameter = 2 * renderDistance + 1;
      int totalVerticalDistance = level.getMaxSectionY() - level.getMinSectionY() + 1;
      int regionsX = (renderDistanceDiameter + 16 - 2) / 8;
      int regionsY = (totalVerticalDistance + 8 - 2) / 4;
      int maxRegions = regionsX * regionsY * regionsX * 2;
      this.uniformStorage = new DynamicUniformStorage("Sodium terrain uniforms", 256, 8);
      this.sectionTimeInfo = RenderSystem.getDevice().createBuffer(() -> "Section time info", 282, maxRegions * 1024L);
      if (RenderSystem.getDevice().getDeviceInfo().features().persistentMapping()) {
         this.sectionTimeInfoMap = this.sectionTimeInfo.map(false, true);
         MemoryUtil.memSet(this.sectionTimeInfoMap.data(), -1);
      } else {
         this.sectionTimeInfoMap = null;
         MappedView mapping = this.sectionTimeInfo.map(false, true);

         try {
            MemoryUtil.memSet(mapping.data(), -1);
         } catch (Throwable var12) {
            if (mapping != null) {
               try {
                  mapping.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (mapping != null) {
            mapping.close();
         }
      }
   }

   public void resizeIfNeeded(int newRequiredIndex) {
      long newSize = Math.max(this.sectionTimeInfo.size() * 2L, newRequiredIndex * 1024L);
      SodiumClientMod.logger().warn("Had to resize the section time buffer to be bigger ({} bytes), this should never be possible in Vanilla.", newSize);
      if (this.sectionTimeInfoMap != null) {
         this.sectionTimeInfoMap.close();
      }

      GpuBuffer oldBuffer = this.sectionTimeInfo;
      this.sectionTimeInfo = RenderSystem.getDevice().createBuffer(() -> "Section time info", 282, newSize);
      RenderSystem.getDevice().createCommandEncoder().copyToBuffer(oldBuffer.slice(), this.sectionTimeInfo.slice(0L, oldBuffer.size()));
      if (RenderSystem.getDevice().getDeviceInfo().features().persistentMapping()) {
         this.sectionTimeInfoMap = this.sectionTimeInfo.map(false, true);
         MemoryUtil.memSet(MemoryUtil.memAddress(this.sectionTimeInfoMap.data()) + oldBuffer.size(), -1, this.sectionTimeInfo.size() - oldBuffer.size());
      } else {
         MappedView mapping = this.sectionTimeInfo.map(false, true);

         try {
            MemoryUtil.memSet(MemoryUtil.memAddress(mapping.data()) + oldBuffer.size(), -1, this.sectionTimeInfo.size() - oldBuffer.size());
         } catch (Throwable var9) {
            if (mapping != null) {
               try {
                  mapping.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (mapping != null) {
            mapping.close();
         }
      }

      oldBuffer.close();
   }

   public void prepareFrame() {
      this.hasUpdatedThisFrame = false;
   }

   public void endFrame() {
      this.uniformStorage.endFrame();
      this.uniformData = null;
   }

   public void update(ChunkRenderMatrices matrices, FogParameters fogParameters) {
      if (!this.hasUpdatedThisFrame) {
         this.hasUpdatedThisFrame = true;
         double subTexelPrecision = 1 << GPULimits.getSubTexelPrecisionBits();
         double subTexelOffset = 3.0517578E-5F;
         TextureAtlasAccessor textureAtlas = (TextureAtlasAccessor)Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
         this.uniformData = this.uniformStorage
            .writeUniform(
               new UniformBufferManager.GlobalUniforms(
                  new Matrix4f(matrices.projection()),
                  new Matrix4f(matrices.modelView()),
                  fogParameters.red(),
                  fogParameters.green(),
                  fogParameters.blue(),
                  fogParameters.alpha(),
                  fogParameters.environmentalStart(),
                  fogParameters.environmentalEnd(),
                  fogParameters.renderStart(),
                  fogParameters.renderEnd(),
                  1.0F / textureAtlas.sodium$getWidth(),
                  1.0F / textureAtlas.sodium$getHeight(),
                  (float)(subTexelOffset - 1.0 / textureAtlas.sodium$getWidth() / subTexelPrecision),
                  (float)(subTexelOffset - 1.0 / textureAtlas.sodium$getHeight() / subTexelPrecision),
                  (float)(1.0 / ((Double)Minecraft.getInstance().options.chunkSectionFadeInTime().get() * 1000.0)),
                  Minecraft.getInstance().options.textureFiltering().get() == TextureFilteringMethod.RGSS ? 1 : 0
               )
            );
      }
   }

   public GpuBufferSlice getUniformBuffer() {
      if (this.uniformData == null) {
         throw new IllegalStateException("Global terrain uniforms have not been updated");
      } else {
         return this.uniformData;
      }
   }

   public GpuBuffer getSectionTimeInfo() {
      return this.sectionTimeInfo;
   }

   public void clearRegionTimes(int id) {
      long regionTimesOffset = id * 1024L;
      if (this.sectionTimeInfoMap != null) {
         long pRegionTimes = MemoryUtil.memAddress(this.sectionTimeInfoMap.data()) + regionTimesOffset;
         MemoryUtil.memSet(pRegionTimes, -1, 1024L);
      } else {
         GpuBufferSlice slice = this.sectionTimeInfo.slice(regionTimesOffset, 1024L);
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(slice, INVALID);
      }
   }

   public void writeMeshTimes(int id, int sectionIndex, int relativeBuiltTime) {
      long sectionTimeOffset = (id * 256L + sectionIndex) * 4L;
      if (sectionTimeOffset >= this.sectionTimeInfo.size()) {
         this.resizeIfNeeded(id);
      }

      if (this.sectionTimeInfoMap != null) {
         long pSectionTime = MemoryUtil.memAddress(this.sectionTimeInfoMap.data()) + sectionTimeOffset;
         MemoryUtil.memPutInt(pSectionTime, relativeBuiltTime);
      } else {
         MemoryStack stack = MemoryStack.stackPush();

         try {
            ByteBuffer data = stack.malloc(4);
            data.putInt(relativeBuiltTime);
            data.flip();
            GpuBufferSlice slice = this.sectionTimeInfo.slice(sectionTimeOffset, 4L);
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(slice, data);
         } catch (Throwable var10) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (stack != null) {
            stack.close();
         }
      }
   }

   public void delete() {
      if (this.sectionTimeInfoMap != null) {
         this.sectionTimeInfoMap.close();
      }

      this.sectionTimeInfo.close();
      this.uniformStorage.close();
   }

   static {
      MemoryUtil.memSet(INVALID, -1);
   }

   private record GlobalUniforms(
      Matrix4f projection,
      Matrix4f modelView,
      float fogRed,
      float fogGreen,
      float fogBlue,
      float fogAlpha,
      float environmentalFogStart,
      float environmentalFogEnd,
      float renderFogStart,
      float renderFogEnd,
      float textureAtlasWidthInverse,
      float textureAtlasHeightInverse,
      float subTexelOffsetX,
      float subTexelOffsetY,
      float fadeInFactor,
      int useRgbaTextureFiltering
   ) implements DynamicUniform {
      public void write(@NonNull ByteBuffer byteBuffer) {
         Std140Builder.intoBuffer(byteBuffer)
            .putMat4f(this.projection)
            .putMat4f(this.modelView)
            .putVec4(this.fogRed, this.fogGreen, this.fogBlue, this.fogAlpha)
            .putVec2(this.environmentalFogStart, this.environmentalFogEnd)
            .putVec2(this.renderFogStart, this.renderFogEnd)
            .putVec2(this.textureAtlasWidthInverse, this.textureAtlasHeightInverse)
            .putVec2(this.subTexelOffsetX, this.subTexelOffsetY)
            .putFloat(this.fadeInFactor)
            .putInt(this.useRgbaTextureFiltering)
            .get();
      }
   }
}
