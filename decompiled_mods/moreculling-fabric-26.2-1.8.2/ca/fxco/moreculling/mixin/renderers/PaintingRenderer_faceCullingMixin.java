package ca.fxco.moreculling.mixin.renderers;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.renderers.ExtendedPaintingRenderState;
import ca.fxco.moreculling.utils.CullingUtils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.PaintingRenderer;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.decoration.painting.Painting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Restriction(conflict = @Condition("smoothmaps"))
@Mixin(PaintingRenderer.class)
public abstract class PaintingRenderer_faceCullingMixin {
   @Shadow
   private static void vertex(Pose pose, VertexConsumer buffer, float x, float y, float u, float v, float z, int nx, int ny, int nz, int lightCoords) {
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/decoration/painting/Painting;Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/painting/Painting;level()Lnet/minecraft/world/level/Level;")
   )
   private void moreculling$getPaintingPos(
      Painting painting, PaintingRenderState renderState, float partialTick, CallbackInfo ci, @Local(ordinal = 0) int width, @Local(ordinal = 1) int height
   ) {
      ((ExtendedPaintingRenderState)renderState).moreculling$setBlockPos(new BlockPos[width][height]);
   }

   @WrapOperation(
      method = "extractRenderState(Lnet/minecraft/world/entity/decoration/painting/Painting;Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;F)V",
      at = @At(value = "NEW", target = "(III)Lnet/minecraft/core/BlockPos;")
   )
   private BlockPos moreculling$getPaintingPos(
      int x,
      int y,
      int z,
      Operation<BlockPos> original,
      @Local(ordinal = 3) int width,
      @Local(ordinal = 2) int height,
      @Local(argsOnly = true) PaintingRenderState renderState
   ) {
      BlockPos pos = (BlockPos)original.call(new Object[]{x, y, z});
      ((ExtendedPaintingRenderState)renderState).moreculling$getBlockPoses()[width][height] = pos;
      return pos;
   }

   @WrapOperation(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/PaintingRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/PaintingRenderer;renderPainting(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;[IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
      )
   )
   private void moreculling$cullFace(
      PaintingRenderer instance,
      PoseStack poseStack,
      SubmitNodeCollector nodeCollector,
      RenderType renderType,
      int[] lightCoords,
      int width,
      int height,
      TextureAtlasSprite variant,
      TextureAtlasSprite paintingAtlas,
      Operation<Void> original,
      PaintingRenderState paintingRenderState
   ) {
      if (!MoreCulling.CONFIG.paintingCulling) {
         original.call(new Object[]{instance, poseStack, nodeCollector, renderType, lightCoords, width, height, variant, paintingAtlas});
      } else {
         nodeCollector.submitCustomGeometry(
            poseStack,
            renderType,
            (pose, consumer) -> {
               float negHalfX = -width / 2.0F;
               float negHalfY = -height / 2.0F;
               float u0 = paintingAtlas.getU0();
               float u1 = paintingAtlas.getU1();
               float v0 = paintingAtlas.getV0();
               float v1 = paintingAtlas.getV1();
               float vY = paintingAtlas.getV(0.0625F);
               float uY = paintingAtlas.getU(0.0625F);
               double d0 = 1.0 / width;
               double d1 = 1.0 / height;
               Direction direction = paintingRenderState.direction;
               Direction opposite = direction.getOpposite();

               for (int x = 0; x < width; x++) {
                  for (int y = 0; y < height; y++) {
                     float x1 = negHalfX + x;
                     float x2 = negHalfX + (x + 1);
                     float y1 = negHalfY + y;
                     float y2 = negHalfY + (y + 1);
                     int light = lightCoords[x + y * width];
                     float fU0 = variant.getU((float)(d0 * (width - x)));
                     float fU1 = variant.getU((float)(d0 * (width - (x + 1))));
                     float fV0 = variant.getV((float)(d1 * (height - y)));
                     float fV1 = variant.getV((float)(d1 * (height - (y + 1))));
                     vertex(pose, consumer, x2, y1, fU1, fV0, -0.03125F, 0, 0, -1, light);
                     vertex(pose, consumer, x1, y1, fU0, fV0, -0.03125F, 0, 0, -1, light);
                     vertex(pose, consumer, x1, y2, fU0, fV1, -0.03125F, 0, 0, -1, light);
                     vertex(pose, consumer, x2, y2, fU1, fV1, -0.03125F, 0, 0, -1, light);
                     if (!CullingUtils.shouldCullPaintingBack(
                        ((ExtendedPaintingRenderState)paintingRenderState).moreculling$getBlockPoses()[x][y], direction, opposite
                     )) {
                        vertex(pose, consumer, x2, y2, u1, v0, 0.03125F, 0, 0, 1, light);
                        vertex(pose, consumer, x1, y2, u0, v0, 0.03125F, 0, 0, 1, light);
                        vertex(pose, consumer, x1, y1, u0, v1, 0.03125F, 0, 0, 1, light);
                        vertex(pose, consumer, x2, y1, u1, v1, 0.03125F, 0, 0, 1, light);
                     }

                     if (y == height - 1) {
                        vertex(pose, consumer, x2, y2, u0, v0, -0.03125F, 0, 1, 0, light);
                        vertex(pose, consumer, x1, y2, u1, v0, -0.03125F, 0, 1, 0, light);
                        vertex(pose, consumer, x1, y2, u1, vY, 0.03125F, 0, 1, 0, light);
                        vertex(pose, consumer, x2, y2, u0, vY, 0.03125F, 0, 1, 0, light);
                     }

                     if (y == 0) {
                        vertex(pose, consumer, x2, y1, u0, v0, 0.03125F, 0, -1, 0, light);
                        vertex(pose, consumer, x1, y1, u1, v0, 0.03125F, 0, -1, 0, light);
                        vertex(pose, consumer, x1, y1, u1, vY, -0.03125F, 0, -1, 0, light);
                        vertex(pose, consumer, x2, y1, u0, vY, -0.03125F, 0, -1, 0, light);
                     }

                     if (x == width - 1) {
                        vertex(pose, consumer, x2, y2, uY, v0, 0.03125F, -1, 0, 0, light);
                        vertex(pose, consumer, x2, y1, uY, v1, 0.03125F, -1, 0, 0, light);
                        vertex(pose, consumer, x2, y1, u0, v1, -0.03125F, -1, 0, 0, light);
                        vertex(pose, consumer, x2, y2, u0, v0, -0.03125F, -1, 0, 0, light);
                     }

                     if (x == 0) {
                        vertex(pose, consumer, x1, y2, uY, v0, -0.03125F, 1, 0, 0, light);
                        vertex(pose, consumer, x1, y1, uY, v1, -0.03125F, 1, 0, 0, light);
                        vertex(pose, consumer, x1, y1, u0, v1, 0.03125F, 1, 0, 0, light);
                        vertex(pose, consumer, x1, y2, u0, v0, 0.03125F, 1, 0, 0, light);
                     }
                  }
               }
            }
         );
      }
   }
}
