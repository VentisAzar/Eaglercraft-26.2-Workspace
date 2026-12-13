package ca.fxco.moreculling.api.renderers;

import ca.fxco.moreculling.api.renderers.modelsubmit.MorecullingBlockModelSubmit;
import ca.fxco.moreculling.utils.DirectionUtils;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.EncodingFormat;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.MutableQuadViewImpl;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class MorecullingFabricBlockModelFeatureRenderer extends MorecullingBlockModelFeatureRenderer {
   private final QuadInstance quadInstance = new QuadInstance();
   private final MorecullingFabricBlockModelFeatureRenderer.BufferCache bufferCache = new MorecullingFabricBlockModelFeatureRenderer.BufferCache();
   private final MutableQuadViewImpl emitter = new MutableQuadViewImpl() {
      {
         this.data = new int[EncodingFormat.TOTAL_STRIDE];
         this.clear();
      }

      protected void emitDirectly() {
         if (!MorecullingFabricBlockModelFeatureRenderer.this.submit.shouldCull(this.cullFace() != null ? this.cullFace() : this.nominalFace())) {
            MorecullingFabricBlockModelFeatureRenderer.this.bufferQuad(this);
         }
      }
   };
   private MorecullingBlockModelSubmit submit;

   @Override
   protected void buildGroup(@NonNull FeatureFrameContext context, List<MorecullingBlockModelSubmit> submits) {
      MorecullingFabricBlockModelFeatureRenderer.BufferCache bufferCache = this.bufferCache;
      MutableQuadViewImpl emitter = this.emitter;

      for (MorecullingBlockModelSubmit submit : submits) {
         bufferCache.prepare(submit.renderType(), submit.sheetedDecalPose());
         this.quadInstance.setLightCoords(submit.lightCoords());
         this.quadInstance.setOverlayCoords(submit.overlayCoords());

         for (BlockStateModelPart part : submit.modelParts()) {
            this.putPartQuads(submit, part, submit.pose(), this.quadInstance, submit.tintColor(), submit.tintLayers(), bufferCache);
         }

         if (submit.mesh() != null) {
            this.submit = submit;
            ((Mesh)submit.mesh()).outputTo(emitter);
         }
      }

      bufferCache.clear();
      this.submit = null;
   }

   private void putPartQuads(
      MorecullingBlockModelSubmit submit,
      BlockStateModelPart part,
      Pose pose,
      QuadInstance quadInstance,
      int baseTintColor,
      int[] tintLayers,
      MorecullingFabricBlockModelFeatureRenderer.BufferCache bufferCache
   ) {
      for (Direction direction : DirectionUtils.DIRECTIONS) {
         if (!submit.shouldCull(direction)) {
            for (BakedQuad quad : part.getQuads(direction)) {
               VertexConsumer buffer = bufferCache.getBuffer(quad.materialInfo().layer());
               if (buffer != null) {
                  putQuad(pose, quad, quadInstance, baseTintColor, tintLayers, buffer);
               }
            }
         }
      }

      for (BakedQuad quad : part.getQuads(null)) {
         if (!submit.shouldCull(quad.direction())) {
            VertexConsumer buffer = bufferCache.getBuffer(quad.materialInfo().layer());
            if (buffer != null) {
               putQuad(pose, quad, quadInstance, baseTintColor, tintLayers, buffer);
            }
         }
      }
   }

   private void bufferQuad(MutableQuadViewImpl quad) {
      VertexConsumer buffer = this.bufferCache.getBuffer(quad.chunkLayer());
      if (buffer != null) {
         if (quad.emissive()) {
            quad.lightmap(15728880, 15728880, 15728880, 15728880);
         } else {
            quad.minLightmap(this.submit.lightCoords());
         }

         int[] tintLayers = this.submit.tintLayers();
         int baseTintColor = this.submit.tintColor();
         int tintIndex = quad.tintIndex();
         boolean useTintLayer = tintIndex != -1 && tintIndex < tintLayers.length;
         quad.multiplyColor(useTintLayer ? ARGB.multiply(baseTintColor, tintLayers[tintIndex]) : baseTintColor);
         quad.buffer(this.submit.overlayCoords(), this.submit.pose(), buffer);
      }
   }

   private static void putQuad(Pose pose, BakedQuad quad, QuadInstance instance, int baseTintColor, int[] tintLayers, VertexConsumer buffer) {
      int tintIndex = quad.materialInfo().tintIndex();
      boolean useTintLayer = tintIndex != -1 && tintIndex < tintLayers.length;
      instance.setColor(useTintLayer ? ARGB.multiply(baseTintColor, tintLayers[tintIndex]) : baseTintColor);
      buffer.putBakedQuad(pose, quad, instance);
   }

   public class BufferCache {
      private RenderType renderTypeFunction;
      private @Nullable Pose sheetedDecalPose;
      private @Nullable ChunkSectionLayer lastLayer;
      private @Nullable VertexConsumer lastBuffer;

      public void prepare(RenderType renderTypeFunction, @Nullable Pose sheetedDecalPose) {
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
            RenderType renderType = this.renderTypeFunction;
            if (renderType == null) {
               this.lastBuffer = null;
            } else {
               VertexConsumer buffer = MorecullingFabricBlockModelFeatureRenderer.this.getVertexBuilder(renderType);
               this.lastBuffer = (VertexConsumer)(this.sheetedDecalPose != null
                  ? new SheetedDecalTextureGenerator(buffer, this.sheetedDecalPose, 1.0F)
                  : buffer);
            }
         }

         return this.lastBuffer;
      }
   }
}
