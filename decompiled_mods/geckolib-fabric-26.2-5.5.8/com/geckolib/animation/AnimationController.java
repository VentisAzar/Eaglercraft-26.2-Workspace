package com.geckolib.animation;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.state.AnimationTimeline;
import com.geckolib.animation.state.ControllerState;
import com.geckolib.animation.state.KeyFrameEvent;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.keyframeevent.CustomInstructionKeyframeData;
import com.geckolib.cache.animation.keyframeevent.KeyFrameData;
import com.geckolib.cache.animation.keyframeevent.ParticleKeyframeData;
import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.loading.math.MolangQueries;
import com.geckolib.loading.math.value.Variable;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.ClientUtil;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class AnimationController<T extends GeoAnimatable> {
   protected final String name;
   protected final AnimationController.AnimationStateHandler<T> stateHandler;
   protected final Supplier<Map<String, RawAnimation>> triggerableAnimations = Suppliers.memoize(Object2ObjectOpenHashMap::new);
   protected AnimationController.@Nullable KeyframeEventHandler<T, SoundKeyframeData> soundKeyframeHandler = null;
   protected AnimationController.@Nullable KeyframeEventHandler<T, ParticleKeyframeData> particleKeyframeHandler = null;
   protected AnimationController.@Nullable KeyframeEventHandler<T, CustomInstructionKeyframeData> customKeyframeHandler = null;
   protected boolean additiveAnimations = false;
   protected int transitionTicks;
   protected double animationSpeed = 1.0;
   protected boolean handlesTriggeredAnimations = false;
   protected @Nullable EasingType easingOverride = null;
   protected @Nullable AnimationTimeline timeline = null;
   protected PlayState playState = PlayState.STOP;
   protected @Nullable RawAnimation currentRawAnimation = null;
   protected @Nullable AnimationPoint transitionFromPoint = null;
   protected @Nullable AnimationPoint animationPoint = null;
   protected double timelineTime = -1.0;
   protected double lastAnimatableAge = 0.0;
   protected double triggeredAnimTime = -1.0;
   protected static final int NOT_TRIGGERED = -1;
   protected static final int NOT_ANIMATING = -1;
   protected static final int FINISHED_ANIMATING = -2;

   public AnimationController(AnimationController.AnimationStateHandler<T> stateHandler) {
      this("Default", 0, stateHandler);
   }

   public AnimationController(String name, AnimationController.AnimationStateHandler<T> stateHandler) {
      this(name, 0, stateHandler);
   }

   public AnimationController(String name, int transitionTicks, AnimationController.AnimationStateHandler<T> stateHandler) {
      this.name = name;
      this.stateHandler = stateHandler;
      this.transitionTicks = transitionTicks;
   }

   public String getName() {
      return this.name;
   }

   public PlayState getPlayState() {
      return this.playState;
   }

   public int getTransitionTicks() {
      return this.transitionTicks;
   }

   public double getAnimationSpeed() {
      return this.animationSpeed;
   }

   public @Nullable AnimationTimeline getTimeline() {
      return this.timeline;
   }

   public double getCurrentTimelineTime() {
      return this.timelineTime;
   }

   public double getCurrentAnimationTime() {
      return this.animationPoint == null ? 0.0 : this.animationPoint.animTime();
   }

   public @Nullable AnimationPoint getCurrentAnimationPoint() {
      return this.animationPoint;
   }

   public @Nullable RawAnimation getCurrentRawAnimation() {
      return this.currentRawAnimation;
   }

   public boolean isPlayingTriggeredAnimation() {
      return this.triggeredAnimTime >= 0.0 && this.animationPoint != null && this.timeline != null && this.timelineTime >= 0.0;
   }

   public boolean hasAnimationFinished() {
      if (this.animationPoint == null || this.timeline == null) {
         return false;
      } else {
         return !this.animationPoint.hasFinished() ? false : this.timelineTime == -2.0 || this.timelineTime >= this.timeline.lastAnimationEndTime();
      }
   }

   public boolean isAnimatingBones() {
      if (this.animationPoint == null || this.timeline == null || this.timelineTime < 0.0) {
         return false;
      } else {
         return this.playState == PlayState.STOP && this.timeline.getTransitionLength() == 0
            ? false
            : this.animationPoint.animation().boneAnimations().length > 0
               || this.transitionFromPoint != null && this.transitionFromPoint.animation().boneAnimations().length > 0;
      }
   }

   public boolean isTransitioning() {
      return this.timeline != null && this.timelineTime >= 0.0 && this.timeline.getStage(this.timelineTime).isTransition();
   }

   public AnimationController<T> setSoundKeyframeHandler(AnimationController.KeyframeEventHandler<T, SoundKeyframeData> soundHandler) {
      this.soundKeyframeHandler = soundHandler;
      return this;
   }

   public AnimationController<T> setParticleKeyframeHandler(AnimationController.KeyframeEventHandler<T, ParticleKeyframeData> particleHandler) {
      this.particleKeyframeHandler = particleHandler;
      return this;
   }

   public AnimationController<T> setCustomInstructionKeyframeHandler(
      AnimationController.KeyframeEventHandler<T, CustomInstructionKeyframeData> customInstructionHandler
   ) {
      this.customKeyframeHandler = customInstructionHandler;
      return this;
   }

   public AnimationController<T> setAnimationSpeed(double speed) {
      this.animationSpeed = speed;
      return this;
   }

   public AnimationController<T> setTransitionTicks(int ticks) {
      this.transitionTicks = ticks;
      return this;
   }

   public AnimationController<T> setOverrideEasingType(EasingType easingType) {
      this.easingOverride = easingType;
      return this;
   }

   public AnimationController<T> additiveAnimations() {
      this.additiveAnimations = true;
      return this;
   }

   public AnimationController<T> receiveTriggeredAnimations() {
      this.handlesTriggeredAnimations = true;
      return this;
   }

   public AnimationController<T> triggerableAnim(String name, RawAnimation animation) {
      ((Map)this.triggerableAnimations.get()).put(name, animation);
      return this;
   }

   public void setAnimation(RawAnimation rawAnimation) {
      if (rawAnimation == null || rawAnimation.getStageCount() == 0) {
         GeckoLibConstants.LOGGER.warn("Tried to set an empty or null animation on controller {}!", this.name);
      } else if (!rawAnimation.equals(this.currentRawAnimation) || this.playState == PlayState.STOP) {
         this.currentRawAnimation = rawAnimation;
         this.transitionFromPoint = this.getCurrentTimelineTime() > 0.0 ? this.animationPoint : null;
         this.animationPoint = null;
         this.triggeredAnimTime = -1.0;
      }
   }

   public boolean triggerAnimation(String animName) {
      RawAnimation animation = (RawAnimation)((Map)this.triggerableAnimations.get()).get(animName);
      if (animation == null) {
         return false;
      }

      this.currentRawAnimation = animation;
      this.transitionFromPoint = this.getCurrentTimelineTime() > 0.0 ? this.animationPoint : null;
      this.triggeredAnimTime = ClientUtil.getCurrentTick();
      this.animationPoint = null;
      this.playState = PlayState.CONTINUE;
      return true;
   }

   public void setAnimationTime(double animTime) {
      if (animTime < 0.0) {
         throw new IllegalArgumentException("Attempting to set a negative animation time (" + animTime + ") on controller " + this.name + "?");
      }

      if (this.animationPoint != null && this.timeline != null && !(this.timelineTime < 0.0)) {
         AnimationTimeline.Stage stage = this.timeline.getAnimationStage(this.timelineTime);
         if (stage.animation() != this.animationPoint.animation()) {
            stage = this.timeline.getAnimationStage(0.0);
         }

         this.timelineTime = Math.min(stage.startTime() + animTime, stage.endTime());
      } else {
         this.timelineTime = animTime + this.transitionTicks / 20.0F;
      }
   }

   public void setTimelineTime(double timelineTime) {
      this.timelineTime = timelineTime;
   }

   public boolean stopTriggeredAnimation() {
      if (this.triggeredAnimTime == -1.0) {
         return false;
      }

      this.triggeredAnimTime = -1.0;
      if (this.timeline != null && this.animationPoint != null && this.currentRawAnimation != null) {
         this.timelineTime = this.timeline.lastAnimationEndTime();
         this.animationPoint = new AnimationPoint(
            this.animationPoint.animation(),
            this.animationPoint.easingOverride(),
            LoopType.PLAY_ONCE,
            this.animationPoint.animTime(),
            this.animationPoint.keyFramePoints()
         );
      } else {
         this.reset();
      }

      return true;
   }

   public void reset() {
      this.playState = PlayState.STOP;
      this.transitionFromPoint = null;
      this.animationPoint = null;
      this.timeline = null;
      this.currentRawAnimation = null;
      this.timelineTime = 0.0;
      this.triggeredAnimTime = -1.0;
   }

   @Internal
   public @Nullable ControllerState extractControllerState(
      T animatable, GeoRenderState renderState, AnimatableManager<T> manager, MolangQueries.Actor<T> actor, GeoModel<T> geoModel
   ) {
      if (!this.checkControllerState(animatable, renderState, manager, geoModel)) {
         return null;
      }

      Reference2DoubleMap<Variable> queryValues = new Reference2DoubleOpenHashMap();
      MolangQueries.buildActorVariables(actor, this.getUsedVariables(), queryValues);
      return new ControllerState(
         this.animationPoint,
         this.transitionFromPoint,
         this.timeline.getTransitionTime(this.timelineTime),
         this.timeline.getTransitionLength(),
         this.additiveAnimations,
         this.easingOverride,
         renderState,
         queryValues
      );
   }

   @Internal
   protected boolean checkControllerState(T animatable, GeoRenderState renderState, AnimatableManager<T> manager, GeoModel<T> geoModel) {
      boolean wasStopped = this.playState == PlayState.STOP;
      int transitionTicks = this.transitionTicks;
      RawAnimation prevRawAnimation = this.currentRawAnimation;
      double prevAnimationSpeed = this.animationSpeed;
      double prevTimelineTime = this.timelineTime;
      double currentAge = renderState.getAnimatableAge();
      float partialTick = renderState.getPartialTick();
      double timeDelta = this.playState != PlayState.PAUSE && partialTick != 1.0F
         ? (this.safetyCheckTickLinearity(currentAge, this.lastAnimatableAge) - this.lastAnimatableAge) / 20.0 * prevAnimationSpeed
         : 0.0;
      this.timelineTime = this.timeline == null
         ? -1.0
         : (this.timelineTime < 0.0 ? this.timelineTime : Mth.clamp(this.timelineTime + timeDelta, 0.0, this.timeline.totalTime()));
      if (partialTick != 1.0F || Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false) == 1.0F) {
         this.lastAnimatableAge = currentAge;
      }

      if (this.triggeredAnimTime == -1.0 || this.handlesTriggeredAnimations) {
         this.playState = this.stateHandler.handle(new AnimationTest<>(animatable, renderState, manager, this));
      }

      if (this.playState != PlayState.STOP) {
         if (this.animationPoint != null && Objects.equals(prevRawAnimation, this.currentRawAnimation)) {
            if (this.timelineTime >= 0.0 || timeDelta < 0.0 == (this.timelineTime == -2.0)) {
               this.progressExistingAnimation(animatable, renderState, prevTimelineTime, timeDelta);
            }
         } else {
            this.initializeNewAnimation(animatable, renderState, geoModel, prevAnimationSpeed, transitionTicks);
         }
      } else if (!wasStopped) {
         if (this.timelineTime >= 0.0) {
            this.timelineTime = this.timeline == null ? -1.0 : this.timeline.lastAnimationEndTime();
         }
      } else if (this.animationPoint != null && this.timeline != null && (this.timelineTime >= 0.0 || timeDelta < 0.0 == (this.timelineTime == -2.0))) {
         this.progressExistingAnimation(animatable, renderState, prevTimelineTime, timeDelta);
      }

      return this.isAnimatingBones();
   }

   @Internal
   protected void initializeNewAnimation(T animatable, GeoRenderState renderState, GeoModel<T> geoModel, double prevAnimSpeed, int prevTransitionTicks) {
      if (this.currentRawAnimation != null) {
         double startTimeOffset = this.triggeredAnimTime >= 0.0
            ? (this.safetyCheckTickLinearity(ClientUtil.getCurrentTick(), this.triggeredAnimTime) - this.triggeredAnimTime) / 20.0 * prevAnimSpeed
            : 0.0;
         this.timeline = AnimationTimeline.create(
            this.currentRawAnimation, animatable, geoModel, this.triggeredAnimTime > 0.0 ? prevTransitionTicks : this.transitionTicks
         );
         if (this.timeline != null) {
            this.timelineTime = startTimeOffset;
            this.animationPoint = this.timeline.createAnimationPoint(this.timelineTime, this.animationPoint, this.easingOverride);
            if (startTimeOffset > 0.0) {
               this.timeline
                  .triggerKeyframeMarkersBetween(
                     animatable, renderState, 0.0, startTimeOffset, this, this.soundKeyframeHandler, this.particleKeyframeHandler, this.customKeyframeHandler
                  );
            }

            this.validateKeyframeListeners(animatable);
         }
      }
   }

   @Internal
   protected void progressExistingAnimation(T animatable, GeoRenderState renderState, double prevTimelineTime, double timeAdvanced) {
      if (timeAdvanced != 0.0 && this.animationPoint != null && this.timeline != null) {
         boolean isBacktracking = timeAdvanced < 0.0;
         if (this.timelineTime < 0.0 && isBacktracking == (this.timelineTime == -2.0)) {
            this.timelineTime = isBacktracking ? this.timeline.totalTime() : 0.0;
         }

         AnimationTimeline.Stage prevAnimStage = this.timeline.getAnimationStage(prevTimelineTime);
         AnimationTimeline.Stage currentAnimStage = this.timeline.getAnimationStage(this.timelineTime);
         if (this.transitionFromPoint != null && prevAnimStage != currentAnimStage) {
            this.transitionFromPoint = null;
         }

         if (prevAnimStage != currentAnimStage || this.timelineTime >= currentAnimStage.endTime()) {
            double preLoopTimelineTime = this.timelineTime;
            if (!isBacktracking
               && this.playState != PlayState.STOP
               && this.animationPoint.loopType().shouldKeepPlaying(animatable, this.animationPoint, prevAnimStage, renderState, this)) {
               this.timeline
                  .triggerKeyframeMarkersBetween(
                     animatable,
                     renderState,
                     prevTimelineTime,
                     prevAnimStage.endTime(),
                     this,
                     this.soundKeyframeHandler,
                     this.particleKeyframeHandler,
                     this.customKeyframeHandler
                  );
               this.animationPoint = this.timeline.createAnimationPoint(this.timelineTime, this.animationPoint, this.easingOverride);
               this.transitionFromPoint = null;
               if (this.timelineTime > prevAnimStage.startTime() && this.timelineTime < Math.min(preLoopTimelineTime, prevAnimStage.endTime())) {
                  this.timeline
                     .triggerKeyframeMarkersBetween(
                        animatable,
                        renderState,
                        prevAnimStage.startTime(),
                        this.timelineTime,
                        this,
                        this.soundKeyframeHandler,
                        this.particleKeyframeHandler,
                        this.customKeyframeHandler
                     );
               }

               return;
            }

            if (prevTimelineTime < currentAnimStage.endTime() && this.timelineTime < this.timeline.lastAnimationEndTime()) {
               this.transitionFromPoint = prevTimelineTime < this.timelineTime
                  ? this.animationPoint
                  : this.timeline.createAnimationPoint(currentAnimStage.endTime(), null, this.easingOverride);
            }
         }

         this.timeline
            .triggerKeyframeMarkersBetween(
               animatable,
               renderState,
               prevTimelineTime,
               this.timelineTime,
               this,
               this.soundKeyframeHandler,
               this.particleKeyframeHandler,
               this.customKeyframeHandler
            );
         this.animationPoint = this.timeline.createAnimationPoint(this.timelineTime, this.animationPoint, this.easingOverride);
         if (timeAdvanced > 0.0 ? this.timelineTime >= this.timeline.totalTime() : this.timelineTime == 0.0) {
            this.timelineTime = isBacktracking ? -1.0 : -2.0;
         }
      }
   }

   @Internal
   public Set<Variable> getUsedVariables() {
      if (this.animationPoint == null) {
         return Set.of();
      }

      Set<Variable> usedVariables = new ReferenceArraySet(this.animationPoint.animation().usedVariables());
      if (this.transitionFromPoint != null) {
         usedVariables.addAll(this.transitionFromPoint.animation().usedVariables());
      }

      return usedVariables;
   }

   @Internal
   public boolean isTriggeredAnimation(String animName) {
      return this.currentRawAnimation != null && this.currentRawAnimation.equals(((Map)this.triggerableAnimations.get()).get(animName));
   }

   @Internal
   private void validateKeyframeListeners(T animatable) {
      if (this.timeline != null) {
         for (AnimationTimeline.Stage stage : this.timeline.stages()) {
            Animation animation = stage.animation();
            Animation.KeyframeMarkers markers = animation.keyframeMarkers();
            if (markers.customInstructions().length > 0 && this.customKeyframeHandler == null) {
               GeckoLibConstants.LOGGER
                  .warn(
                     "AnimationController {} for {} loaded animation {} with custom instruction keyframe markers, but no custom instruction handler has been set!",
                     this.name,
                     animatable.getClass().getName(),
                     animation.name()
                  );
            }

            if (markers.sounds().length > 0 && this.soundKeyframeHandler == null) {
               GeckoLibConstants.LOGGER
                  .warn(
                     "AnimationController {} for {} loaded animation {} with sound instruction keyframe markers, but no sound instruction handler has been set!",
                     this.name,
                     animatable.getClass().getName(),
                     animation.name()
                  );
            }

            if (markers.particles().length > 0 && this.particleKeyframeHandler == null) {
               GeckoLibConstants.LOGGER
                  .warn(
                     "AnimationController {} for {} loaded animation {} with particle instruction keyframe markers, but no particle instruction handler has been set!",
                     this.name,
                     animatable.getClass().getName(),
                     animation.name()
                  );
            }
         }
      }
   }

   @Internal
   private double safetyCheckTickLinearity(double currentTick, double compareTo) {
      if (currentTick > compareTo) {
         return currentTick;
      } else {
         return currentTick < compareTo - 1.0 ? compareTo : (int)compareTo + (currentTick - (int)currentTick);
      }
   }

   @FunctionalInterface
   public interface AnimationStateHandler<A extends GeoAnimatable> {
      PlayState handle(AnimationTest<A> var1);
   }

   @FunctionalInterface
   public interface KeyframeEventHandler<A extends GeoAnimatable, E extends KeyFrameData> {
      void handle(KeyFrameEvent<A, E> var1);
   }
}
