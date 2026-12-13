package com.geckolib.animatable.stateless;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import org.jetbrains.annotations.ApiStatus.Internal;

public sealed interface StatelessAnimatable permits StatelessGeoEntity, StatelessGeoBlockEntity, StatelessGeoSingletonAnimatable, StatelessGeoObject {
   default void playAnimation(String animation) {
      this.playAnimation(RawAnimation.begin().thenPlay(animation));
   }

   default void playLoopingAnimation(String animation) {
      this.playAnimation(RawAnimation.begin().thenLoop(animation));
   }

   default void playAndHoldAnimation(String animation) {
      this.playAnimation(RawAnimation.begin().thenPlayAndHold(animation));
   }

   default void stopAnimation(RawAnimation animation) {
      this.stopAnimation(animation.getStageCount() == 1 ? animation.getAnimationStages().getFirst().animationName() : animation.toString());
   }

   void playAnimation(RawAnimation var1);

   void stopAnimation(String var1);

   @Internal
   default void handleClientAnimationPlay(GeoAnimatable animatable, long animatableId, RawAnimation animation) {
      AnimatableManager<GeoAnimatable> animatableManager = animatable.getAnimatableInstanceCache().getManagerForId(animatableId);
      String animKey = animation.getStageCount() == 1 ? animation.getAnimationStages().getFirst().animationName() : animation.toString();
      AnimationController<?> controller = animatableManager.getAnimationControllers().computeIfAbsent(animKey, StatelessAnimationController::new);
      if (controller instanceof StatelessAnimationController statelessController) {
         statelessController.setCurrentAnimation(animation);
      }
   }

   @Internal
   default void handleClientAnimationStop(GeoAnimatable animatable, long animatableId, String animName) {
      AnimatableManager<GeoAnimatable> animatableManager = animatable.getAnimatableInstanceCache().getManagerForId(animatableId);
      if (animatableManager.getAnimationControllers().get(animName) instanceof StatelessAnimationController statelessController) {
         statelessController.setCurrentAnimation(null);
      }
   }
}
