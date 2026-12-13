package ca.fxco.moreculling.mixin.renderers;

import ca.fxco.moreculling.api.renderers.ExtendedBlockModelRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Restriction(conflict = @Condition("fabric-renderer-api-v1"))
@Mixin(BlockModelRenderState.class)
public abstract class BlockModelRenderState_cullMixin implements ExtendedBlockModelRenderState {
   @Shadow
   private @Nullable List<BlockStateModelPart> modelParts;
   @Shadow
   private @Nullable IntList tintLayers;
   @Shadow
   private @Nullable Matrix4fc transformation;
   @Shadow
   @Final
   public static int[] EMPTY_TINTS;

   @Override
   public void moreculling$submitModelWithoutFace(
      RenderType renderType,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      Direction withoutFace
   ) {
      if (this.modelParts != null && !this.modelParts.isEmpty()) {
         List<BlockStateModelPart> modelPartsCopy = new ObjectArrayList(this.modelParts);
         int[] tints = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
         if (this.transformation != null) {
            poseStack.pushPose();
            poseStack.mulPose(this.transformation);
            submitNodeCollector.moreculling$submitBlockModelWithoutFace(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, withoutFace
            );
            poseStack.popPose();
         } else {
            submitNodeCollector.moreculling$submitBlockModelWithoutFace(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, withoutFace
            );
         }
      }
   }

   @Override
   public void moreculling$submitModelForFace(
      RenderType renderType,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      Direction forFace
   ) {
      if (this.modelParts != null && !this.modelParts.isEmpty()) {
         List<BlockStateModelPart> modelPartsCopy = new ObjectArrayList(this.modelParts);
         int[] tints = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
         if (this.transformation != null) {
            poseStack.pushPose();
            poseStack.mulPose(this.transformation);
            submitNodeCollector.moreculling$submitBlockModelForFace(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, forFace
            );
            poseStack.popPose();
         } else {
            submitNodeCollector.moreculling$submitBlockModelForFace(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, forFace
            );
         }
      }
   }

   @Override
   public void moreculling$submitModelFor3Faces(
      RenderType renderType,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      Direction faceX,
      Direction faceY,
      Direction faceZ
   ) {
      if (this.modelParts != null && !this.modelParts.isEmpty()) {
         List<BlockStateModelPart> modelPartsCopy = new ObjectArrayList(this.modelParts);
         int[] tints = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
         if (this.transformation != null) {
            poseStack.pushPose();
            poseStack.mulPose(this.transformation);
            submitNodeCollector.moreculling$submitBlockModelFor3Faces(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, faceX, faceY, faceZ
            );
            poseStack.popPose();
         } else {
            submitNodeCollector.moreculling$submitBlockModelFor3Faces(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, faceX, faceY, faceZ
            );
         }
      }
   }

   @Override
   public void moreculling$submitModelForFaces(
      RenderType renderType,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      Direction[] faces
   ) {
      if (this.modelParts != null && !this.modelParts.isEmpty()) {
         List<BlockStateModelPart> modelPartsCopy = new ObjectArrayList(this.modelParts);
         int[] tints = this.tintLayers != null ? this.tintLayers.toArray(EMPTY_TINTS) : EMPTY_TINTS;
         if (this.transformation != null) {
            poseStack.pushPose();
            poseStack.mulPose(this.transformation);
            submitNodeCollector.moreculling$submitBlockModelForFaces(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, faces
            );
            poseStack.popPose();
         } else {
            submitNodeCollector.moreculling$submitBlockModelForFaces(
               poseStack, renderType, modelPartsCopy, tints, lightCoords, overlayCoords, outlineColor, null, faces
            );
         }
      }
   }
}
