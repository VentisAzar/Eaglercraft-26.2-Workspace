package com.crispytwig.naturalist.client.renderer.entity;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.client.model.animal.duck.DuckBabyModel;
import com.crispytwig.naturalist.client.model.animal.duck.DuckModel;
import com.crispytwig.naturalist.client.renderer.entity.layers.DyeLayer;
import com.crispytwig.naturalist.world.entity.animal.duck.Duck;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.Identifier;

public class DuckRenderer extends NaturalistMobRenderer<Duck> {
   private static final Identifier DUCK = Naturalist.location("textures/entity/duck/duck.png");
   private static final Identifier DUCK_BABY = Naturalist.location("textures/entity/duck/duck_baby.png");
   private static final Identifier QUESO = Naturalist.location("textures/entity/duck/queso.png");

   public DuckRenderer(Context context) {
      super(context, new DuckModel(context.bakeLayer(DuckModel.LAYER_LOCATION)), new DuckBabyModel(context.bakeLayer(DuckBabyModel.LAYER_LOCATION)), 0.3F);
      this.addLayer(new DyeLayer(this, "duck"));
   }

   protected Identifier getTexture(Duck entity) {
      if (entity.hasNonDefaultVariant()) {
         return super.getTexture(entity);
      } else if (entity.isBaby()) {
         return DUCK_BABY;
      } else {
         return entity.hasCustomName() && entity.getName().getString().equalsIgnoreCase("Queso") ? QUESO : DUCK;
      }
   }
}
