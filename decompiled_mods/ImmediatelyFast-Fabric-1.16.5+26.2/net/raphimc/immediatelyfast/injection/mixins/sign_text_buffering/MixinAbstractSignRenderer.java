package net.raphimc.immediatelyfast.injection.mixins.sign_text_buffering;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.feature.sign_text_buffering.SignAtlasRenderTarget;
import net.raphimc.immediatelyfast.injection.interfaces.ISignText;
import org.joml.Matrix4fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
public abstract class MixinAbstractSignRenderer {
   @Shadow
   @Final
   private Font font;

   @Shadow
   protected abstract void submitSignText(SignRenderState var1, PoseStack var2, SubmitNodeCollector var3, SignText var4);

   @Inject(method = "submitSignText", at = @At("HEAD"), cancellable = true)
   private void renderBufferedSignText(SignRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, SignText signText, CallbackInfo ci) {
      if (signText instanceof ISignText mixinSignText) {
         if (mixinSignText.immediatelyFast$shouldCache()) {
            SignAtlasRenderTarget.Slot slot = (SignAtlasRenderTarget.Slot)ImmediatelyFast.signTextCache.slotCache.getIfPresent(signText);
            if (slot == null) {
               int width = this.immediatelyFast$getTextWidth(signText, state.isTextFilteringEnabled, state.maxTextLineWidth);
               int height = 4 * state.textLineHeight;
               if (width <= 0 || height <= 0) {
                  mixinSignText.immediatelyFast$setShouldCache(false);
                  return;
               }

               int padding = signText.hasGlowingText() ? 2 : 0;
               slot = ImmediatelyFast.signTextCache.signAtlasRenderTarget.findSlot(width + padding, height + padding);
               if (slot == null) {
                  ImmediatelyFast.LOGGER
                     .warn(
                        "Failed to find a free slot for sign text ("
                           + ImmediatelyFast.signTextCache.slotCache.size()
                           + " sign texts in atlas). Falling back to immediate mode rendering."
                     );
                  mixinSignText.immediatelyFast$setShouldCache(false);
                  return;
               }

               RenderSystem.backupProjectionMatrix();
               RenderSystem.setProjectionMatrix(ImmediatelyFast.signTextCache.signProjectionMatrix, ProjectionType.ORTHOGRAPHIC);
               Matrix4fStack modelViewMatrix = RenderSystem.getModelViewStack();
               modelViewMatrix.pushMatrix().identity();
               GpuBufferSlice fog = RenderSystem.getShaderFog();
               RenderSystem.setShaderFog(Minecraft.getInstance().gameRenderer.fogRenderer.getBuffer(FogMode.NONE));
               GpuTextureView previousColorTextureOverride = RenderSystem.outputColorTextureOverride;
               GpuTextureView previousDepthTextureOverride = RenderSystem.outputDepthTextureOverride;
               RenderSystem.outputColorTextureOverride = ImmediatelyFast.signTextCache.signAtlasRenderTarget.getColorTextureView();
               RenderSystem.outputDepthTextureOverride = ImmediatelyFast.signTextCache.signAtlasRenderTarget.getDepthTextureView();
               mixinSignText.immediatelyFast$setShouldCache(false);

               try {
                  PoseStack textPoseStack = new PoseStack();
                  textPoseStack.translate(slot.x, slot.y, 0.0F);
                  textPoseStack.translate(slot.width / 2.0F, slot.height / 2.0F, 0.0F);
                  state.drawOutline = true;
                  SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
                  this.submitSignText(state, textPoseStack, submitNodeStorage, signText);
                  Minecraft.getInstance().gameRenderer.featureRenderDispatcher().renderAllFeatures(submitNodeStorage);
               } finally {
                  mixinSignText.immediatelyFast$setShouldCache(true);
                  RenderSystem.outputColorTextureOverride = previousColorTextureOverride;
                  RenderSystem.outputDepthTextureOverride = previousDepthTextureOverride;
                  RenderSystem.setShaderFog(fog);
                  modelViewMatrix.popMatrix();
                  RenderSystem.restoreProjectionMatrix();
               }

               ImmediatelyFast.signTextCache.slotCache.put(signText, slot);
            }

            float u0 = (float)slot.x / SignAtlasRenderTarget.ATLAS_SIZE;
            float u1 = ((float)slot.x + slot.width) / SignAtlasRenderTarget.ATLAS_SIZE;
            float v0 = 1.0F - (float)slot.y / SignAtlasRenderTarget.ATLAS_SIZE;
            float v1 = 1.0F - ((float)slot.y + slot.height) / SignAtlasRenderTarget.ATLAS_SIZE;
            int lightCoords = signText.hasGlowingText() ? 15728880 : state.lightCoords;
            poseStack.pushPose();
            poseStack.translate(-slot.width / 2.0F, -slot.height / 2.0F, 0.0F);
            SignAtlasRenderTarget.Slot finalSlot = slot;
            submitNodeCollector.submitCustomGeometry(poseStack, ImmediatelyFast.signTextCache.renderType, (entry, vertexConsumer) -> {
               vertexConsumer.addVertex(entry, 0.0F, finalSlot.height, 0.0F).setColor(255, 255, 255, 255).setUv(u0, v1).setLight(lightCoords);
               vertexConsumer.addVertex(entry, finalSlot.width, finalSlot.height, 0.0F).setColor(255, 255, 255, 255).setUv(u1, v1).setLight(lightCoords);
               vertexConsumer.addVertex(entry, finalSlot.width, 0.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u1, v0).setLight(lightCoords);
               vertexConsumer.addVertex(entry, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u0, v0).setLight(lightCoords);
            });
            poseStack.popPose();
            ci.cancel();
         }
      }
   }

   @Unique
   private int immediatelyFast$getTextWidth(SignText signText, boolean filterText, int maxLineWidth) {
      FormattedCharSequence[] renderMessages = signText.getRenderMessages(filterText, textComponent -> {
         List<FormattedCharSequence> list = this.font.split(textComponent, maxLineWidth);
         return list.isEmpty() ? FormattedCharSequence.EMPTY : list.getFirst();
      });
      int width = 0;

      for (FormattedCharSequence line : renderMessages) {
         width = Math.max(width, this.font.width(line));
      }

      if (width % 2 != 0) {
         width++;
      }

      return width;
   }
}
