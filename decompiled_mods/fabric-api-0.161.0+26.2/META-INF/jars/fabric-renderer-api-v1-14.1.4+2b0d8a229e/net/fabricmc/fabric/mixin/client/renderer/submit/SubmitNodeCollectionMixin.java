package net.fabricmc.fabric.mixin.client.renderer.submit;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.TranslucentFeatureRenderPhase;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SubmitNodeCollection.class)
abstract class SubmitNodeCollectionMixin implements OrderedSubmitNodeCollector {
   @Shadow
   @Final
   public SimpleFeatureRenderPhase solid;
   @Shadow
   @Final
   public TranslucentFeatureRenderPhase translucentBlocksAndItems;
   @Shadow
   @Final
   public SimpleFeatureRenderPhase breakingOverlay;
   @Shadow
   @Final
   public SimpleFeatureRenderPhase outline;

   @Shadow
   private static @Nullable RenderType getOutlineRenderType(RenderType renderType) {
      return null;
   }

   public void submitBlockModel(
      PoseStack poseStack,
      Function<ChunkSectionLayer, RenderType> renderTypeFunction,
      boolean translucent,
      List<BlockStateModelPart> parts,
      Mesh mesh,
      int[] tintLayers,
      int lightCoords,
      int overlayCoords,
      int outlineColor
   ) {
      Pose pose = poseStack.last().copy();
      Function<ChunkSectionLayer, RenderType> filteringRenderTypeFunction = layer -> {
         RenderType renderType = renderTypeFunction.apply(layer);
         return renderType.isOutline() ? null : renderType;
      };
      ExtendedBlockModelSubmit submit = new ExtendedBlockModelSubmit(
         pose, filteringRenderTypeFunction, parts, mesh, tintLayers, lightCoords, overlayCoords, -1, null
      );
      if (translucent) {
         this.translucentBlocksAndItems.submit(submit);
      } else {
         this.solid.submit(submit);
      }

      if (outlineColor != 0) {
         Function<ChunkSectionLayer, RenderType> outlineRenderTypeFunction = layer -> getOutlineRenderType(renderTypeFunction.apply(layer));
         this.outline
            .submit(
               new ExtendedBlockModelSubmit(
                  pose, outlineRenderTypeFunction, parts, mesh, BlockModelRenderState.EMPTY_TINTS, 15728880, OverlayTexture.NO_OVERLAY, outlineColor, null
               )
            );
      }
   }

   public void submitBreakingBlockModel(PoseStack poseStack, List<BlockStateModelPart> parts, Mesh mesh, int progress) {
      Pose pose = poseStack.last().copy();
      RenderType renderType = (RenderType)ModelBakery.DESTROY_TYPES.get(progress);
      this.breakingOverlay
         .submit(
            new ExtendedBlockModelSubmit(
               pose, var1x -> renderType, List.copyOf(parts), mesh, BlockModelRenderState.EMPTY_TINTS, 15728880, OverlayTexture.NO_OVERLAY, 0, pose
            )
         );
   }

   public void submitItem(
      PoseStack poseStack,
      ItemDisplayContext displayContext,
      int lightCoords,
      int overlayCoords,
      int outlineColor,
      int[] tintLayers,
      List<BakedQuad> quads,
      MeshView mesh,
      FoilType foilType
   ) {
      Pose pose = poseStack.last().copy();
      ExtendedItemSubmit submit = new ExtendedItemSubmit(pose, displayContext, lightCoords, overlayCoords, 0, tintLayers, quads, mesh, foilType);
      if (submit.hasTranslucency()) {
         this.translucentBlocksAndItems.submit(submit);
      } else {
         this.solid.submit(submit);
      }

      if (outlineColor != 0) {
         this.outline
            .submit(
               new ExtendedItemSubmit(
                  pose, displayContext, 15728880, OverlayTexture.NO_OVERLAY, outlineColor, LayerRenderState.EMPTY_TINTS, quads, mesh, FoilType.NONE
               )
            );
      }
   }

   @Redirect(
      method = "submitMovingBlock",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;hasMaterialFlag(I)Z")
   )
   private boolean hasMaterialFlagProxy(
      BlockStateModel model, @MaterialFlags int flag, @Local(name = "movingBlockRenderState") MovingBlockRenderState movingBlockRenderState
   ) {
      BlockState blockState = movingBlockRenderState.blockState;
      long randomSeed = blockState.getSeed(movingBlockRenderState.randomSeedPos);
      RandomSource random = RandomSource.createThreadLocalInstance(randomSeed);
      return model.hasMaterialFlag(movingBlockRenderState, movingBlockRenderState.blockPos, blockState, random, flag);
   }
}
