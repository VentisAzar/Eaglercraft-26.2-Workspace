package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.fish.CatfishModel;
import com.crispytwig.naturalist.client.renderer.entity.state.NaturalistRenderState;
import com.crispytwig.naturalist.world.entity.animal.fish.Catfish;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class CatfishRenderer extends NaturalistMobRenderer<Catfish> {
   public CatfishRenderer(Context context) {
      super(context, new CatfishModel(context.bakeLayer(CatfishModel.LAYER_LOCATION)), 0.0F);
   }

   protected void setupRotations(NaturalistRenderState<Catfish> state, PoseStack poseStack, float bodyRot, float entityScale) {
      super.setupRotations(state, poseStack, bodyRot, entityScale);
      poseStack.mulPose(Axis.ZP.rotationDegrees(-state.entity.swimTilt.getTilt(state.partialTick)));
   }
}
