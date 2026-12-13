package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.client.model.animal.mole.DirtTrailModel;
import com.crispytwig.naturalist.client.renderer.entity.state.NaturalistRenderState;
import com.crispytwig.naturalist.world.entity.animal.mole.DirtTrail;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class DirtTrailRenderer extends EntityRenderer<DirtTrail, NaturalistRenderState<DirtTrail>> {
   private static final Identifier TEXTURE = Naturalist.location("textures/entity/mole.png");
   private final DirtTrailModel model;

   public DirtTrailRenderer(Context context) {
      super(context);
      this.model = new DirtTrailModel(context.bakeLayer(DirtTrailModel.LAYER_LOCATION));
      this.shadowRadius = 0.0F;
   }

   public NaturalistRenderState<DirtTrail> createRenderState() {
      return new NaturalistRenderState<>();
   }

   public void extractRenderState(DirtTrail entity, NaturalistRenderState<DirtTrail> state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.entity = entity;
      state.partialTick = partialTick;
   }

   public void submit(NaturalistRenderState<DirtTrail> state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
      DirtTrail entity = state.entity;
      poseStack.pushPose();
      poseStack.translate(0.0, -(entity.getId() % 3) * 0.0625, 0.0);
      poseStack.mulPose(Axis.YP.rotationDegrees(entity.getId() * 61 % 360));
      if (entity.isSmall()) {
         poseStack.scale(0.6F, 0.6F, 0.6F);
      }

      poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
      poseStack.translate(0.0F, 0.01F, 0.0F);
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      poseStack.translate(0.0F, -1.5F, 0.0F);
      submitNodeCollector.submitModel(
         this.model, state, poseStack, this.model.renderType(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null
      );
      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, camera);
   }
}
