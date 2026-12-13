package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.dragonfly.DragonflyModel;
import com.crispytwig.naturalist.world.entity.animal.dragonfly.Dragonfly;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class DragonflyRenderer extends NaturalistMobRenderer<Dragonfly> {
   public DragonflyRenderer(Context context) {
      super(context, new DragonflyModel(context.bakeLayer(DragonflyModel.LAYER_LOCATION)), 0.4F);
   }
}
