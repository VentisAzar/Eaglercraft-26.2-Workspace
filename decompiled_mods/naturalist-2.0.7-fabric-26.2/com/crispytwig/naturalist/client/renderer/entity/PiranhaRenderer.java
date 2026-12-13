package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.fish.PiranhaModel;
import com.crispytwig.naturalist.client.renderer.entity.state.NaturalistRenderState;
import com.crispytwig.naturalist.world.entity.animal.fish.Piranha;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class PiranhaRenderer extends NaturalistMobRenderer<Piranha> {
   public PiranhaRenderer(Context context) {
      super(context, new PiranhaModel(context.bakeLayer(PiranhaModel.LAYER_LOCATION)), 0.0F);
   }

   protected void setupRotations(NaturalistRenderState<Piranha> state, PoseStack poseStack, float bodyRot, float entityScale) {
      super.setupRotations(state, poseStack, bodyRot, entityScale);
      poseStack.mulPose(Axis.ZP.rotationDegrees(-state.entity.swimTilt.getTilt(state.partialTick)));
   }
}
