package net.caffeinemc.mods.sodium.client.gpu.device.context;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.mixin.core.RenderPassAccessor;
import net.caffeinemc.mods.sodium.mixin.core.VulkanRenderPassAccessor;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.VK13;
import org.lwjgl.vulkan.VkCommandBuffer;

public abstract class VKDrawContext extends DrawContext {
   protected VkCommandBuffer cmdBuf;
   protected long layout;

   @Override
   public void updateData(RenderRegion region, CameraTransform camera) {
      float x = getCameraTranslation(region.getOriginX(), camera.intX, camera.fracX);
      float y = getCameraTranslation(region.getOriginY(), camera.intY, camera.fracY);
      float z = getCameraTranslation(region.getOriginZ(), camera.intZ, camera.fracZ);
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long memory = stack.nmalloc(20);
         MemoryUtil.memPutFloat(memory, x);
         MemoryUtil.memPutFloat(memory + 4L, y);
         MemoryUtil.memPutFloat(memory + 8L, z);
         MemoryUtil.memPutInt(memory + 12L, Math.toIntExact(System.currentTimeMillis() - region.getCreationTime()));
         MemoryUtil.memPutInt(memory + 16L, region.getId());
         VK13.nvkCmdPushConstants(this.cmdBuf, this.layout, Integer.MAX_VALUE, 0, 20, memory);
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

   @Override
   public void setContext(RenderPass pass, RenderPipeline pipeline) {
      this.pass = pass;
      VulkanRenderPassAccessor passBackend = (VulkanRenderPassAccessor)((RenderPassAccessor)pass).getBackend();
      this.layout = passBackend.sodium$getPipeline().pipelineLayout();
      this.cmdBuf = passBackend.sodium$getCommandBuffer();
   }
}
