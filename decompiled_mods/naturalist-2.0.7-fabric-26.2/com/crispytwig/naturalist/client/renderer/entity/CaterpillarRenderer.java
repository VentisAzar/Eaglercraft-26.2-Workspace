package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.butterfly.CaterpillarModel;
import com.crispytwig.naturalist.world.entity.animal.butterfly.Caterpillar;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class CaterpillarRenderer extends NaturalistMobRenderer<Caterpillar> {
   public CaterpillarRenderer(Context context) {
      super(context, new CaterpillarModel(context.bakeLayer(CaterpillarModel.LAYER_LOCATION)), 0.3F);
   }
}
