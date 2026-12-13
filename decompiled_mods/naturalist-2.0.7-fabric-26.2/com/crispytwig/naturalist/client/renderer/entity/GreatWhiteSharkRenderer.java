package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.greatwhiteshark.GreatWhiteSharkModel;
import com.crispytwig.naturalist.client.renderer.entity.state.NaturalistRenderState;
import com.crispytwig.naturalist.world.entity.animal.greatwhiteshark.GreatWhiteShark;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class GreatWhiteSharkRenderer extends NaturalistMobRenderer<GreatWhiteShark> {
   public GreatWhiteSharkRenderer(Context context) {
      super(context, new GreatWhiteSharkModel(context.bakeLayer(GreatWhiteSharkModel.LAYER_LOCATION)), 0.0F);
   }

   protected void setupRotations(NaturalistRenderState<GreatWhiteShark> state, PoseStack poseStack, float bodyRot, float entityScale) {
      super.setupRotations(state, poseStack, state.entity.getRenderYaw(state.partialTick), entityScale);
   }
}
