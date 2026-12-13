package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.client.model.animal.boar.BoarBabyModel;
import com.crispytwig.naturalist.client.model.animal.boar.BoarModel;
import com.crispytwig.naturalist.world.entity.animal.boar.Boar;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class BoarRenderer extends NaturalistMobRenderer<Boar> {
   public BoarRenderer(Context context) {
      super(context, new BoarModel(context.bakeLayer(BoarModel.LAYER_LOCATION)), new BoarBabyModel(context.bakeLayer(BoarBabyModel.LAYER_LOCATION)), 0.7F);
   }
}
