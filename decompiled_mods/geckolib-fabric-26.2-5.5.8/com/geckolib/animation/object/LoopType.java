package com.geckolib.animation.object;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.animation.state.AnimationTimeline;
import com.geckolib.renderer.base.GeoRenderState;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@FunctionalInterface
public interface LoopType {
   Map<String, LoopType> LOOP_TYPES = new ConcurrentHashMap<>(4);
   LoopType DEFAULT = register(
      "default",
      (animatable, animationPoint, timelineStage, renderState, controller) -> animationPoint.animation()
         .loopType()
         .shouldKeepPlaying(animatable, animationPoint, timelineStage, renderState, controller)
   );
   LoopType PLAY_ONCE = register("play_once", register("false", (var0, var1, var2, var3, var4) -> false));
   LoopType HOLD_ON_LAST_FRAME = register("hold_on_last_frame", (var0, var1, timelineStage, var3, controller) -> {
      controller.setTimelineTime(timelineStage.endTime());
      return true;
   });
   LoopType LOOP = register("loop", register("true", (var0, var1, timelineStage, var3, controller) -> {
      controller.setTimelineTime(timelineStage.startTime() + (controller.getCurrentTimelineTime() - timelineStage.endTime()));
      return true;
   }));

   boolean shouldKeepPlaying(
      GeoAnimatable var1, AnimationPoint var2, AnimationTimeline.Stage var3, GeoRenderState var4, AnimationController<? extends GeoAnimatable> var5
   );

   default String getId() throws IllegalStateException {
      for (String loopType : LOOP_TYPES.keySet()) {
         if (LOOP_TYPES.get(loopType) == this) {
            return loopType;
         }
      }

      throw new IllegalStateException("LoopType has not been registered before being used!");
   }

   static LoopType fromString(String name) {
      return LOOP_TYPES.getOrDefault(name, PLAY_ONCE);
   }

   static LoopType register(String name, LoopType loopType) {
      LOOP_TYPES.put(name, loopType);
      return loopType;
   }
}
