package com.geckolib.animatable.stateless;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class StatelessAnimationController extends AnimationController<GeoAnimatable> {
   protected @Nullable RawAnimation currentAnim = null;

   public StatelessAnimationController(String name) {
      super(name, StatelessAnimationController::overrideStateHandler);
   }

   public void setCurrentAnimation(@Nullable RawAnimation animation) {
      this.currentAnim = animation;
   }

   @Internal
   protected static PlayState overrideStateHandler(AnimationTest<GeoAnimatable> test) {
      return test.controller() instanceof StatelessAnimationController controller && controller.currentAnim != null
         ? test.setAndContinue(controller.currentAnim)
         : PlayState.STOP;
   }
}
