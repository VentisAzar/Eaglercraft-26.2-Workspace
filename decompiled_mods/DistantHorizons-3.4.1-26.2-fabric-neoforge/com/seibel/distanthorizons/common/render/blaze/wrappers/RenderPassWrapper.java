package com.seibel.distanthorizons.common.render.blaze.wrappers;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seibel.distanthorizons.common.render.blaze.wrappers.texture.IDhBlazeTexture;
import com.seibel.distanthorizons.common.render.blaze.wrappers.uniform.BlazeUniformBufferWrapper;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

public class RenderPassWrapper implements AutoCloseable {
   public static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final GpuDevice GPU_DEVICE = RenderSystem.getDevice();
   private static final CommandEncoder COMMAND_ENCODER = GPU_DEVICE.createCommandEncoder();
   private final RenderPass renderPass;
   private final boolean ownsRenderPass;

   public RenderPassWrapper(RenderPass existingRenderPass) {
      this.renderPass = existingRenderPass;
      this.ownsRenderPass = false;
   }

   public RenderPassWrapper(Supplier<String> nameGetterFunc, IDhBlazeTexture colorTexture, IDhBlazeTexture depthTexture) {
      this.ownsRenderPass = true;
      this.renderPass = COMMAND_ENCODER.createRenderPass(
         nameGetterFunc, colorTexture.getTextureView(), Optional.empty(), depthTexture.getTextureView(), OptionalDouble.empty()
      );
   }

   public void bindTexture(String name, IDhBlazeTexture textureView) {
      this.renderPass.bindTexture(name, textureView.getTextureView(), textureView.getTextureSampler());
   }

   public void setVertexBuffer(GpuBuffer buffer) {
      this.renderPass.setVertexBuffer(0, buffer.slice());
   }

   public void setIndexBuffer(GpuBuffer buffer) {
      this.renderPass.setIndexBuffer(buffer, IndexType.INT);
   }

   public void setUniform(String uniformName, BlazeUniformBufferWrapper uniformBuffer) {
      this.renderPass.setUniform(uniformName, uniformBuffer.getGpuBuffer());
   }

   public RenderPass getRenderPass() {
      return this.renderPass;
   }

   public void setPipeline(RenderPipeline pipeline) {
      this.renderPass.setPipeline(pipeline);
   }

   public void draw(int vertexCount) {
      this.renderPass.draw(vertexCount, 1, 0, 0);
   }

   public void drawIndexed(int indexCount) {
      this.renderPass.drawIndexed(indexCount, 1, 0, 0, 0);
   }

   @Override
   public void close() {
      if (this.ownsRenderPass) {
         this.renderPass.close();
      }
   }
}
