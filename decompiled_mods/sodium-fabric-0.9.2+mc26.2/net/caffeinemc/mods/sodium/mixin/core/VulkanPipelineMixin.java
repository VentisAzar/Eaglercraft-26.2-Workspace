package net.caffeinemc.mods.sodium.mixin.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vulkan.VulkanRenderPipeline;
import java.nio.LongBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkPipelineLayoutCreateInfo;
import org.lwjgl.vulkan.VkPushConstantRange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VulkanRenderPipeline.class)
public class VulkanPipelineMixin {
   @WrapOperation(
      method = "compile",
      at = @At(
         value = "INVOKE",
         target = "Lorg/lwjgl/vulkan/VkPipelineLayoutCreateInfo;pSetLayouts(Ljava/nio/LongBuffer;)Lorg/lwjgl/vulkan/VkPipelineLayoutCreateInfo;"
      )
   )
   private static VkPipelineLayoutCreateInfo sodium$fixPipelineLayout(
      VkPipelineLayoutCreateInfo instance,
      LongBuffer value,
      Operation<VkPipelineLayoutCreateInfo> original,
      @Local RenderPipeline pipeline,
      @Local MemoryStack stack
   ) {
      if (pipeline.getLocation().getNamespace().contains("sodium")) {
         instance.pPushConstantRanges(VkPushConstantRange.calloc(1, stack).offset(0).size(20).stageFlags(Integer.MAX_VALUE));
      }

      return (VkPipelineLayoutCreateInfo)original.call(new Object[]{instance, value});
   }
}
