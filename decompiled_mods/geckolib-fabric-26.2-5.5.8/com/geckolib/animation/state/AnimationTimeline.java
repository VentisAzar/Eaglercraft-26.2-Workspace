package com.geckolib.animation.state;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.object.LoopType;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.keyframeevent.CustomInstructionKeyframeData;
import com.geckolib.cache.animation.keyframeevent.KeyFrameData;
import com.geckolib.cache.animation.keyframeevent.ParticleKeyframeData;
import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public record AnimationTimeline(AnimationTimeline.Stage[] stages) {
   public double lastAnimationEndTime() {
      AnimationTimeline.Stage stage = this.stages[this.stages.length - 1];
      return stage.isTransition ? stage.startTime : stage.endTime;
   }

   public double totalTime() {
      return this.stages[this.stages.length - 1].endTime;
   }

   public int getStageIndex(double timelineTime) {
      for (int i = 0; i < this.stages.length; i++) {
         if (timelineTime < this.stages[i].endTime) {
            return i;
         }
      }

      return this.stages.length - 1;
   }

   public AnimationTimeline.Stage getStage(double timelineTime) {
      return this.stages[this.getStageIndex(timelineTime)];
   }

   public int getTransitionLength() {
      return this.stages[0].isTransition ? Mth.ceil(this.stages[0].endTime * 20.0) : 0;
   }

   public double getTransitionTime(double timelineTime) {
      AnimationTimeline.Stage stage = this.getStage(timelineTime);
      return stage.isTransition ? timelineTime - stage.startTime : -1.0;
   }

   public AnimationTimeline.Stage getAnimationStage(double timelineTime) {
      int stageIndex = this.getStageIndex(timelineTime);
      AnimationTimeline.Stage stage = this.stages[stageIndex];
      if (!stage.isTransition) {
         return stage;
      } else {
         return stageIndex >= this.stages.length - 1 ? this.stages[stageIndex - 1] : this.stages[stageIndex + 1];
      }
   }

   public boolean hasFinishedAnimations(double timelineTime) {
      return timelineTime >= this.lastAnimationEndTime();
   }

   public AnimationPoint createAnimationPoint(double timelineTime, @Nullable AnimationPoint existingPoint, @Nullable EasingType easingOverride) {
      int stageIndex = this.getStageIndex(timelineTime);
      AnimationTimeline.Stage stage = this.stages[stageIndex];
      double time = timelineTime - stage.startTime;
      if (stage.isTransition) {
         boolean isReset = stageIndex >= this.stages.length - 1;
         stage = this.stages[isReset ? stageIndex - 1 : stageIndex + 1];
         time = isReset ? stage.animation.length() : 0.0;
      }

      double existingTime = existingPoint == null ? 0.0 : stage.startTime + existingPoint.animTime();
      return existingPoint != null && existingPoint.animation() == stage.animation && !(this.totalTime() - existingTime < existingTime)
         ? existingPoint.createNext(time)
         : AnimationPoint.createFor(stage.animation, easingOverride, stage.loopType(), time);
   }

   public <T extends GeoAnimatable> void triggerKeyframeMarkersBetween(
      T animatable,
      GeoRenderState renderState,
      double fromTime,
      double toTime,
      AnimationController<T> controller,
      AnimationController.@Nullable KeyframeEventHandler<T, SoundKeyframeData> soundHandler,
      AnimationController.@Nullable KeyframeEventHandler<T, ParticleKeyframeData> particleHandler,
      AnimationController.@Nullable KeyframeEventHandler<T, CustomInstructionKeyframeData> customInstructionHandler
   ) {
      if (soundHandler != null || particleHandler != null || customInstructionHandler != null) {
         List<SoundKeyframeData> soundMarkers = null;
         List<ParticleKeyframeData> particleMarkers = null;
         List<CustomInstructionKeyframeData> customInstructionMarkers = null;
         double minTime = Math.min(fromTime, toTime);
         double maxTime = Math.max(fromTime, toTime);

         for (AnimationTimeline.Stage stage : this.stages) {
            if (stage.startTime > maxTime) {
               break;
            }

            if (stage.endTime > minTime && !stage.isTransition && !stage.animation.keyframeMarkers().isEmpty()) {
               double animFromTime = Math.max(0.0, minTime - stage.startTime);
               double animToTime = Math.min(stage.animation.length(), maxTime - stage.startTime);
               if (soundHandler != null && stage.animation.keyframeMarkers().sounds().length > 0) {
                  if (soundMarkers == null) {
                     soundMarkers = new ObjectArrayList();
                  }

                  soundMarkers.addAll(this.getKeyframesForAnimation(animFromTime, animToTime, stage.animation.keyframeMarkers().sounds()));
               }

               if (particleHandler != null && stage.animation.keyframeMarkers().particles().length > 0) {
                  if (particleMarkers == null) {
                     particleMarkers = new ObjectArrayList();
                  }

                  particleMarkers.addAll(this.getKeyframesForAnimation(animFromTime, animToTime, stage.animation.keyframeMarkers().particles()));
               }

               if (customInstructionHandler != null && stage.animation.keyframeMarkers().customInstructions().length > 0) {
                  if (customInstructionMarkers == null) {
                     customInstructionMarkers = new ObjectArrayList();
                  }

                  customInstructionMarkers.addAll(
                     this.getKeyframesForAnimation(animFromTime, animToTime, stage.animation.keyframeMarkers().customInstructions())
                  );
               }
            }
         }

         if (soundMarkers != null && !soundMarkers.isEmpty()) {
            for (SoundKeyframeData soundData : toTime < fromTime ? soundMarkers.reversed() : soundMarkers) {
               soundHandler.handle(new KeyFrameEvent<>(animatable, renderState, controller, soundData));
            }
         }

         if (particleMarkers != null && !particleMarkers.isEmpty()) {
            for (ParticleKeyframeData particleData : toTime < fromTime ? particleMarkers.reversed() : particleMarkers) {
               particleHandler.handle(new KeyFrameEvent<>(animatable, renderState, controller, particleData));
            }
         }

         if (customInstructionMarkers != null && !customInstructionMarkers.isEmpty()) {
            for (CustomInstructionKeyframeData customData : toTime < fromTime ? customInstructionMarkers.reversed() : customInstructionMarkers) {
               customInstructionHandler.handle(new KeyFrameEvent<>(animatable, renderState, controller, customData));
            }
         }
      }
   }

   private <M extends KeyFrameData> List<M> getKeyframesForAnimation(double startTime, double endTime, M[] markers) {
      List<M> validMarkers = new ObjectArrayList();

      for (M marker : markers) {
         if (marker.getTime() > endTime) {
            break;
         }

         if (marker.getTime() > startTime || startTime == 0.0) {
            validMarkers.add(marker);
         }
      }

      return validMarkers;
   }

   public static <T extends GeoAnimatable> @Nullable AnimationTimeline create(RawAnimation rawAnimation, T animatable, GeoModel<T> model, int transitionTicks) {
      List<RawAnimation.Stage> rawStages = rawAnimation.getAnimationStages();
      List<AnimationTimeline.Stage> stages = new ObjectArrayList(rawStages.size());
      double transitionTime = transitionTicks / 20.0F;
      double currentTime = 0.0;

      for (RawAnimation.Stage stage : rawStages) {
         Animation animation = AnimationProcessor.getOrCreateAnimation(stage, animatable, model);
         if (animation != null) {
            if (transitionTime > 0.0) {
               stages.add(AnimationTimeline.Stage.transition(currentTime, transitionTime, animation));
               currentTime += transitionTime;
            }

            stages.add(AnimationTimeline.Stage.animation(currentTime, animation, stage.loopType()));
            currentTime += animation.length();
         }
      }

      if (stages.isEmpty()) {
         return null;
      }

      if (transitionTime > 0.0) {
         stages.add(AnimationTimeline.Stage.transition(currentTime, transitionTime, stages.getLast().animation()));
      }

      return new AnimationTimeline(stages.toArray(new AnimationTimeline.Stage[0]));
   }

   public record Stage(double startTime, double endTime, boolean isTransition, Animation animation, @Nullable LoopType loopType) {
      private static AnimationTimeline.Stage transition(double startTime, double transitionTime, Animation animation) {
         return new AnimationTimeline.Stage(startTime, startTime + transitionTime, true, animation, null);
      }

      private static AnimationTimeline.Stage animation(double startTime, Animation animation, LoopType loopType) {
         return new AnimationTimeline.Stage(startTime, startTime + animation.length(), false, animation, loopType);
      }
   }
}
