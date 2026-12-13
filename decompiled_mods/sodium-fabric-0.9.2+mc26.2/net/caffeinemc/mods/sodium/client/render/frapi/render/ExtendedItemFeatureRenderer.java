package net.caffeinemc.mods.sodium.client.render.frapi.render;

import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.ExtendedMutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.frapi.wrapper.MutableQuadViewWrapper;
import net.caffeinemc.mods.sodium.client.render.model.EncodingFormat;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.mixin.frapi.ItemFeatureRendererAccessor;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.render.submit.ExtendedItemSubmit;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jspecify.annotations.Nullable;

public class ExtendedItemFeatureRenderer extends RenderTypeFeatureRenderer<ExtendedItemSubmit> {
   private final MutableQuadViewImpl emitter = new MutableQuadViewImpl() {
      {
         this.data = new int[EncodingFormat.TOTAL_STRIDE];
         this.clear();
      }

      @Override
      public void emitDirectly() {
         switch (ExtendedItemFeatureRenderer.this.outputType) {
            case MAIN:
               ExtendedItemFeatureRenderer.this.bufferMain(this);
               break;
            case OUTLINE:
               ExtendedItemFeatureRenderer.this.bufferOutline(this);
               break;
            case FOIL:
               ExtendedItemFeatureRenderer.this.bufferFoil(this);
         }
      }
   };
   private ExtendedItemSubmit submit;
   private @Nullable Pose foilDecalPose;
   private ExtendedItemFeatureRenderer.OutputType outputType;

   protected void buildGroup(FeatureFrameContext context, List<ExtendedItemSubmit> submits) {
      for (ExtendedItemSubmit submit : submits) {
         this.prepareSubmit(submit, false);
      }

      for (ExtendedItemSubmit submit : submits) {
         this.prepareSubmit(submit, true);
      }

      this.submit = null;
      this.foilDecalPose = null;
   }

   private void prepareSubmit(ExtendedItemSubmit submit, boolean foil) {
      this.submit = submit;
      if (foil) {
         this.foilDecalPose = null;
         this.outputType = ExtendedItemFeatureRenderer.OutputType.FOIL;
      } else if (submit.outlineColor() != 0) {
         this.outputType = ExtendedItemFeatureRenderer.OutputType.OUTLINE;
      } else {
         this.outputType = ExtendedItemFeatureRenderer.OutputType.MAIN;
      }

      QuadEmitter emitter = ((ExtendedMutableQuadViewImpl)this.emitter).getWrapper();
      emitter.clear();
      List<BakedQuad> vanillaQuads = submit.quads();

      for (int i = 0; i < vanillaQuads.size(); i++) {
         BakedQuad q = vanillaQuads.get(i);
         emitter.fromBakedQuad(q);
         emitter.emit();
      }

      submit.mesh().outputTo(emitter);
   }

   private void bufferMain(MutableQuadViewImpl q) {
      MutableQuadViewWrapper quad = ((ExtendedMutableQuadViewImpl)q).getWrapper();
      if (quad.emissive()) {
         quad.lightmap(15728880, 15728880, 15728880, 15728880);
      } else {
         quad.minLightmap(this.submit.lightCoords());
      }

      int tintIndex = quad.tintIndex();
      if (tintIndex >= 0 && tintIndex < this.submit.tintLayers().length) {
         quad.multiplyColor(this.submit.tintLayers()[tintIndex]);
      }

      quad.buffer(this.submit.overlayCoords(), this.submit.pose(), this.getVertexBuilder(quad.itemRenderType()));
   }

   private void bufferOutline(MutableQuadViewImpl q) {
      MutableQuadViewWrapper quad = ((ExtendedMutableQuadViewImpl)q).getWrapper();
      RenderType renderType = (RenderType)quad.itemRenderType().outline().orElse(null);
      if (renderType != null) {
         int outlineColor = this.submit.outlineColor();
         quad.color(outlineColor, outlineColor, outlineColor, outlineColor);
         quad.buffer(this.submit.overlayCoords(), this.submit.pose(), this.getVertexBuilder(renderType));
      }
   }

   private void bufferFoil(MutableQuadViewImpl q) {
      MutableQuadViewWrapper quad = ((ExtendedMutableQuadViewImpl)q).getWrapper();
      FoilType quadFoilType = quad.foilType();
      FoilType foilType = quadFoilType == null ? this.submit.foilType() : quadFoilType;
      if (foilType != FoilType.NONE) {
         Pose foilDecalPose;
         if (foilType == FoilType.SPECIAL) {
            if (this.foilDecalPose == null) {
               this.foilDecalPose = ItemFeatureRendererAccessor.fabric_computeFoilDecalPose(this.submit.displayContext(), this.submit.pose());
            }

            foilDecalPose = this.foilDecalPose;
         } else {
            foilDecalPose = null;
         }

         VertexConsumer foilBuffer = this.getFoilBuffer(quad.itemRenderType(), foilDecalPose);
         quad.buffer(this.submit.overlayCoords(), this.submit.pose(), foilBuffer);
      }
   }

   private VertexConsumer getFoilBuffer(RenderType renderType, @Nullable Pose foilDecalPose) {
      RenderType foilRenderType = ItemFeatureRendererAccessor.fabric_useTransparentGlint(renderType) ? RenderTypes.glintTranslucent() : RenderTypes.glint();
      VertexConsumer foilBuffer = this.getVertexBuilder(foilRenderType);
      if (foilDecalPose != null) {
         foilBuffer = new SheetedDecalTextureGenerator(foilBuffer, foilDecalPose, 0.0078125F);
      }

      return foilBuffer;
   }

   private enum OutputType {
      MAIN,
      OUTLINE,
      FOIL;
   }
}
