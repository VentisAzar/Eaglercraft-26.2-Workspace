package com.geckolib.animation.state;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.cache.animation.keyframeevent.KeyFrameData;
import com.geckolib.renderer.base.GeoRenderState;

public record KeyFrameEvent<T extends GeoAnimatable, E extends KeyFrameData>(
   T animatable, GeoRenderState renderState, AnimationController<T> controller, E keyframeData
) {
   public float getPartialTick() {
      return this.renderState.getPartialTick();
   }

   public double getAnimationTick() {
      return this.controller.getCurrentAnimationTime();
   }
}
