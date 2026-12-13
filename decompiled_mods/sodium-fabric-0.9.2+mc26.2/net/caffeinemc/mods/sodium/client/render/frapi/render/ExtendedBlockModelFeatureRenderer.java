package net.caffeinemc.mods.sodium.client.render.frapi.render;

import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.ExtendedMutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.model.EncodingFormat;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedBlockModelSubmit;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

public class ExtendedBlockModelFeatureRenderer extends RenderTypeFeatureRenderer<ExtendedBlockModelSubmit> {
   private static final Direction[] DIRECTIONS = Direction.values();
   private final QuadInstance quadInstance = new QuadInstance();
   private final ExtendedBlockModelFeatureRenderer.BufferCache bufferCache = new ExtendedBlockModelFeatureRenderer.BufferCache();
   private final MutableQuadViewImpl emitter = new MutableQuadViewImpl() {
      {
         this.data = new int[EncodingFormat.TOTAL_STRIDE];
         this.clear();
      }

      @Override
      public void emitDirectly() {
         ExtendedBlockModelFeatureRenderer.this.bufferQuad(this);
      }
   };
   private ExtendedBlockModelSubmit submit;

   protected void buildGroup(FeatureFrameContext context, List<ExtendedBlockModelSubmit> submits) {
      ExtendedBlockModelFeatureRenderer.BufferCache bufferCache = this.bufferCache;
      MutableQuadViewImpl emitter = this.emitter;

      for (ExtendedBlockModelSubmit submit : submits) {
         bufferCache.prepare(submit.renderTypeFunction(), submit.sheetedDecalPose());
         this.quadInstance.setLightCoords(submit.lightCoords());
         this.quadInstance.setOverlayCoords(submit.overlayCoords());

         for (BlockStateModelPart part : submit.modelParts()) {
            this.putPartQuads(part, submit.pose(), this.quadInstance, submit.tintColor(), submit.tintLayers(), bufferCache);
         }

         if (submit.mesh() != null) {
            this.submit = submit;
            submit.mesh().outputTo(((ExtendedMutableQuadViewImpl)emitter).getWrapper());
         }
      }

      bufferCache.clear();
      this.submit = null;
   }

   private void putPartQuads(
      BlockStateModelPart part,
      Pose pose,
      QuadInstance quadInstance,
      int baseTintColor,
      int[] tintLayers,
      ExtendedBlockModelFeatureRenderer.BufferCache bufferCache
   ) {
      for (Direction direction : DIRECTIONS) {
         for (BakedQuad quad : part.getQuads(direction)) {
            VertexConsumer buffer = bufferCache.getBuffer(quad.materialInfo().layer());
            if (buffer != null) {
               putQuad(pose, quad, quadInstance, baseTintColor, tintLayers, buffer);
            }
         }
      }

      for (BakedQuad quad : part.getQuads(null)) {
         VertexConsumer buffer = bufferCache.getBuffer(quad.materialInfo().layer());
         if (buffer != null) {
            putQuad(pose, quad, quadInstance, baseTintColor, tintLayers, buffer);
         }
      }
   }

   private static void putQuad(Pose pose, BakedQuad quad, QuadInstance instance, int baseTintColor, int[] tintLayers, VertexConsumer buffer) {
      int tintIndex = quad.materialInfo().tintIndex();
      boolean useTintLayer = tintIndex != -1 && tintIndex < tintLayers.length;
      instance.setColor(useTintLayer ? ARGB.multiply(baseTintColor, tintLayers[tintIndex]) : baseTintColor);
      buffer.putBakedQuad(pose, quad, instance);
   }

   private void bufferQuad(MutableQuadViewImpl quad) {
      VertexConsumer buffer = this.bufferCache.getBuffer(quad.getRenderType());
      if (buffer != null) {
         if (quad.emissive()) {
            ((ExtendedMutableQuadViewImpl)quad).getWrapper().lightmap(15728880, 15728880, 15728880, 15728880);
         } else {
            ((ExtendedMutableQuadViewImpl)quad).getWrapper().minLightmap(this.submit.lightCoords());
         }

         int[] tintLayers = this.submit.tintLayers();
         int baseTintColor = this.submit.tintColor();
         int tintIndex = quad.getTintIndex();
         boolean useTintLayer = tintIndex != -1 && tintIndex < tintLayers.length;
         ((ExtendedMutableQuadViewImpl)quad).getWrapper().multiplyColor(useTintLayer ? ARGB.multiply(baseTintColor, tintLayers[tintIndex]) : baseTintColor);
         ((ExtendedMutableQuadViewImpl)quad).getWrapper().buffer(this.submit.overlayCoords(), this.submit.pose(), buffer);
      }
   }

   private class BufferCache {
      private Function<ChunkSectionLayer, @Nullable RenderType> renderTypeFunction;
      private @Nullable Pose sheetedDecalPose;
      private @Nullable ChunkSectionLayer lastLayer;
      private @Nullable VertexConsumer lastBuffer;

      public void prepare(Function<ChunkSectionLayer, @Nullable RenderType> renderTypeFunction, @Nullable Pose sheetedDecalPose) {
         this.renderTypeFunction = renderTypeFunction;
         this.sheetedDecalPose = sheetedDecalPose;
         this.lastLayer = null;
      }

      public void clear() {
         this.renderTypeFunction = null;
         this.sheetedDecalPose = null;
         this.lastLayer = null;
         this.lastBuffer = null;
      }

      public @Nullable VertexConsumer getBuffer(ChunkSectionLayer layer) {
         if (layer != this.lastLayer) {
            this.lastLayer = layer;
            RenderType renderType = this.renderTypeFunction.apply(layer);
            if (renderType == null) {
               this.lastBuffer = null;
            } else {
               VertexConsumer buffer = ExtendedBlockModelFeatureRenderer.this.getVertexBuilder(renderType);
               this.lastBuffer = (VertexConsumer)(this.sheetedDecalPose != null
                  ? new SheetedDecalTextureGenerator(buffer, this.sheetedDecalPose, 1.0F)
                  : buffer);
            }
         }

         return this.lastBuffer;
      }
   }
}
