package com.geckolib.renderer.layer.builtin;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.client.renderer.rendertype.RenderSetup.RenderSetupBuilder;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.SystemUtils;
import org.jspecify.annotations.Nullable;

public class AutoGlowingGeoLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends TextureLayerGeoLayer<T, O, R> {
   private final Map<Identifier, Identifier> emissiveResourceCache = new Object2ObjectOpenHashMap();
   protected static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(AutoGlowingGeoLayer.EmissiveRenderType.createRenderPipeline());

   public AutoGlowingGeoLayer(GeoRenderer<T, O, R> renderer) {
      super(renderer);
   }

   @Override
   protected Identifier getTextureResource(R renderState) {
      return this.emissiveResourceCache.computeIfAbsent(this.renderer.getTextureLocation(renderState), RenderUtil::getEmissiveResource);
   }

   protected boolean shouldRespectWorldLighting(R renderState) {
      return false;
   }

   protected boolean shouldAddZOffset(R renderState) {
      return this.getRenderer() instanceof GeoArmorRenderer;
   }

   protected int getBrightness(R renderState) {
      return 15728640;
   }

   @Override
   protected @Nullable RenderType getRenderType(R renderState) {
      Identifier texture = this.getTextureResource(renderState);
      boolean respectLighting = this.shouldRespectWorldLighting(renderState);
      boolean zOffset = this.shouldAddZOffset(renderState);
      if (renderState instanceof EntityRenderState entityRenderState) {
         boolean invisible = entityRenderState.isInvisible;
         if (invisible && !renderState.getOrDefaultGeckolibData(DataTickets.INVISIBLE_TO_PLAYER, false)) {
            return RenderTypes.entityTranslucentCullItemTarget(texture);
         } else if (entityRenderState.appearsGlowing()) {
            return invisible ? RenderTypes.outline(texture) : AutoGlowingGeoLayer.EmissiveRenderType.getRenderType(texture, true, respectLighting, zOffset);
         } else {
            return invisible ? null : AutoGlowingGeoLayer.EmissiveRenderType.getRenderType(texture, false, respectLighting, zOffset);
         }
      } else {
         return AutoGlowingGeoLayer.EmissiveRenderType.getRenderType(texture, false, respectLighting, zOffset);
      }
   }

   @Override
   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      int packedLight = renderPassInfo.packedLight();
      renderPassInfo.renderState().addGeckolibData(DataTickets.PACKED_LIGHT, this.getBrightness(renderPassInfo.renderState()));
      super.submitRenderTask(renderPassInfo, renderTasks);
      renderPassInfo.renderState().addGeckolibData(DataTickets.PACKED_LIGHT, packedLight);
   }

   public static class EmissiveRenderType {
      private static final Map<AutoGlowingGeoLayer.EmissiveRenderType.Entry, RenderType> CACHE = new ConcurrentHashMap<>();

      public static RenderType getRenderType(Identifier texture, boolean outline, boolean respectLighting, boolean zOffset) {
         return CACHE.computeIfAbsent(
            new AutoGlowingGeoLayer.EmissiveRenderType.Entry(texture, outline, respectLighting, zOffset),
            AutoGlowingGeoLayer.EmissiveRenderType::buildNewInstance
         );
      }

      private static RenderPipeline createRenderPipeline() {
         return RenderPipeline.builder(new Snippet[]{RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET})
            .withLocation(GeckoLibConstants.id("pipeline/emissive"))
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withCull(false)
            .build();
      }

      private static RenderType buildNewInstance(AutoGlowingGeoLayer.EmissiveRenderType.Entry entry) {
         if (!SystemUtils.IS_OS_WINDOWS) {
            return RenderTypes.eyes(entry.texture);
         }

         RenderSetupBuilder builder = RenderSetup.builder(AutoGlowingGeoLayer.RENDER_PIPELINE)
            .withTexture("Sampler0", entry.texture)
            .setLayeringTransform(entry.zOffset ? LayeringTransform.VIEW_OFFSET_Z_LAYERING : LayeringTransform.NO_LAYERING)
            .setOutline(entry.outline ? OutlineProperty.AFFECTS_OUTLINE : OutlineProperty.NONE)
            .sortOnUpload();
         return entry.respectLighting
            ? RenderType.create("geckolib_entity_translucent_emissive", builder.useOverlay().affectsCrumbling().createRenderSetup())
            : RenderType.create("geckolib_emissive", builder.createRenderSetup());
      }

      public record Entry(Identifier texture, boolean outline, boolean respectLighting, boolean zOffset) {
         @Override
         public int hashCode() {
            return Objects.hash(this.texture, this.outline, this.respectLighting, this.zOffset);
         }
      }
   }
}
