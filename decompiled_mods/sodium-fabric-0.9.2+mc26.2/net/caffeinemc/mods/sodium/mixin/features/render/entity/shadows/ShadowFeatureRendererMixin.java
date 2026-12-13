package net.caffeinemc.mods.sodium.mixin.features.render.entity.shadows;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import net.caffeinemc.mods.sodium.api.util.ColorABGR;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import net.minecraft.client.renderer.entity.state.EntityRenderState.ShadowPiece;
import net.minecraft.client.renderer.feature.ShadowFeatureRenderer;
import net.minecraft.client.renderer.feature.ShadowFeatureRenderer.Submit;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShadowFeatureRenderer.class)
public class ShadowFeatureRendererMixin {
   @Unique
   private static final int DEFAULT_NORMAL = NormI8.pack(0.0F, 1.0F, 0.0F);
   @Unique
   private static final int SHADOW_COLOR = ColorABGR.pack(1.0F, 1.0F, 1.0F);

   @Inject(method = "prepare", at = @At("HEAD"), cancellable = true)
   private static void renderShadowPartFast(Submit submit, VertexConsumer builder, CallbackInfo ci) {
      VertexBufferWriter writer = VertexConsumerUtils.convertOrLog(builder);
      if (writer != null) {
         ci.cancel();
         Matrix4fc matrices = submit.pose();

         for (int i = 0; i < submit.pieces().size(); i++) {
            ShadowPiece shadowPiece = (ShadowPiece)submit.pieces().get(i);
            float alpha = shadowPiece.alpha();
            if (alpha >= 0.0F) {
               if (alpha > 1.0F) {
                  alpha = 1.0F;
               }

               AABB box = shadowPiece.shapeBelow().bounds();
               float minX = (float)(shadowPiece.relativeX() + box.minX);
               float maxX = (float)(shadowPiece.relativeX() + box.maxX);
               float minY = (float)(shadowPiece.relativeY() + box.minY);
               float minZ = (float)(shadowPiece.relativeZ() + box.minZ);
               float maxZ = (float)(shadowPiece.relativeZ() + box.maxZ);
               renderShadowPart(matrices, writer, submit.radius(), alpha, minX, maxX, minY, minZ, maxZ);
            }
         }
      }
   }

   @Unique
   private static void renderShadowPart(
      Matrix4fc matPosition, VertexBufferWriter writer, float radius, float alpha, float minX, float maxX, float minY, float minZ, float maxZ
   ) {
      float size = 0.5F * (1.0F / radius);
      float u1 = -minX * size + 0.5F;
      float u2 = -maxX * size + 0.5F;
      float v1 = -minZ * size + 0.5F;
      float v2 = -maxZ * size + 0.5F;
      int color = ColorABGR.withAlpha(SHADOW_COLOR, alpha);
      int normal = DEFAULT_NORMAL;
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long buffer = stack.nmalloc(144);
         long ptr = buffer;
         writeShadowVertex(ptr, matPosition, minX, minY, minZ, u1, v1, color, normal);
         ptr += 36L;
         writeShadowVertex(ptr, matPosition, minX, minY, maxZ, u1, v2, color, normal);
         ptr += 36L;
         writeShadowVertex(ptr, matPosition, maxX, minY, maxZ, u2, v2, color, normal);
         ptr += 36L;
         writeShadowVertex(ptr, matPosition, maxX, minY, minZ, u2, v1, color, normal);
         ptr += 36L;
         writer.push(stack, buffer, 4, EntityVertex.FORMAT);
      } catch (Throwable var22) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var21) {
               var22.addSuppressed(var21);
            }
         }

         throw var22;
      }

      if (stack != null) {
         stack.close();
      }
   }

   @Unique
   private static void writeShadowVertex(long ptr, Matrix4fc matPosition, float x, float y, float z, float u, float v, int color, int normal) {
      float xt = MatrixHelper.transformPositionX(matPosition, x, y, z);
      float yt = MatrixHelper.transformPositionY(matPosition, x, y, z);
      float zt = MatrixHelper.transformPositionZ(matPosition, x, y, z);
      EntityVertex.write(ptr, xt, yt, zt, color, u, v, 15728880, OverlayTexture.NO_OVERLAY, normal);
   }
}
