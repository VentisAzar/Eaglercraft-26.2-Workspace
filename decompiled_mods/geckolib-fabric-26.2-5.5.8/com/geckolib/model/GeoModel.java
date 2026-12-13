package com.geckolib.model;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public abstract class GeoModel<T extends GeoAnimatable> {
   public abstract Identifier getModelResource(GeoRenderState var1);

   public abstract Identifier getTextureResource(GeoRenderState var1);

   public abstract Identifier getAnimationResource(T var1);

   public Identifier[] getAnimationResourceFallbacks(T animatable) {
      return new Identifier[0];
   }

   public void addAdditionalStateData(T animatable, @Nullable Object relatedObject, GeoRenderState renderState) {
   }

   @Internal
   public BakedGeoModel getBakedModel(Identifier location) {
      return GeckoLibResources.getBakedModels().getModel(location);
   }

   @Internal
   public @Nullable Animation getBakedAnimation(T animatable, String name) throws RuntimeException {
      Identifier animationFile = this.getAnimationResource(animatable);
      Identifier[] fallbackFiles = this.getAnimationResourceFallbacks(animatable);
      return GeckoLibResources.getBakedAnimations().getAnimation(animationFile, fallbackFiles, name);
   }
}
