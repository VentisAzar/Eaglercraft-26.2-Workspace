package com.geckolib.animation.state;

import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.object.LoopType;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BoneAnimation;
import com.geckolib.cache.animation.Keyframe;
import com.geckolib.cache.animation.KeyframeStack;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.util.MiscUtil;
import java.util.function.Function;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public record AnimationPoint(Animation animation, @Nullable EasingType easingOverride, LoopType loopType, double animTime, int[][][] keyFramePoints) {
   public static final int NO_KEYFRAME = -2;
   public static final int BEFORE_FIRST_KEYFRAME = -1;

   public boolean hasFinished() {
      return MiscUtil.areFloatsEqual(this.animTime, this.animation.length());
   }

   public int[] scalePoints(int boneAnimationIndex) {
      return this.keyFramePoints[boneAnimationIndex][AnimationPoint.Transform.SCALE.index];
   }

   public int[] rotationPoints(int boneAnimationIndex) {
      return this.keyFramePoints[boneAnimationIndex][AnimationPoint.Transform.ROTATION.index];
   }

   public int[] translationPoints(int boneAnimationIndex) {
      return this.keyFramePoints[boneAnimationIndex][AnimationPoint.Transform.TRANSLATION.index];
   }

   public @Nullable Keyframe getPreviousKeyframe(int boneAnimationIndex, AnimationPoint.Transform transformationType, AnimationPoint.Axis axis) {
      return this.getKeyframe(boneAnimationIndex, transformationType, axis, -1);
   }

   public @Nullable Keyframe getCurrentKeyframe(int boneAnimationIndex, AnimationPoint.Transform transformationType, AnimationPoint.Axis axis) {
      return this.getKeyframe(boneAnimationIndex, transformationType, axis, 0);
   }

   public @Nullable Keyframe getNextKeyframe(int boneAnimationIndex, AnimationPoint.Transform transformationType, AnimationPoint.Axis axis) {
      return this.getKeyframe(boneAnimationIndex, transformationType, axis, 1);
   }

   public @Nullable Keyframe getKeyframe(int boneAnimationIndex, AnimationPoint.Transform transformationType, AnimationPoint.Axis axis, int keyframeOffset) {
      BoneAnimation boneAnimation = this.animation.boneAnimations()[boneAnimationIndex];
      Keyframe[] keyframes = axis.keyframes(transformationType.keyframeStack(boneAnimation));
      int keyframeIndex = this.keyFramePoints[boneAnimationIndex][transformationType.index][axis.index];
      return keyframes.length != 0 && keyframeIndex != -2 ? keyframes[Mth.clamp(keyframeIndex + keyframeOffset, 0, keyframes.length - 1)] : null;
   }

   public AnimationPoint createNext(double animTime) {
      if (MiscUtil.areFloatsEqual(animTime, this.animTime)) {
         return this;
      }

      animTime = Mth.clamp(animTime, 0.0, this.animation.length());
      AnimationPoint animationPoint = new AnimationPoint(this.animation, this.easingOverride, this.loopType, animTime, this.keyFramePoints);
      boolean reverse = animTime < this.animTime;

      for (int i = 0; i < this.keyFramePoints.length; i++) {
         findBonePoints(this.animation.boneAnimations()[i], animationPoint.keyFramePoints[i], animTime, reverse);
      }

      return animationPoint;
   }

   public int findBoneIndex(GeoBone bone) {
      BoneAnimation[] boneAnimations = this.animation.boneAnimations();

      for (int i = 0; i < boneAnimations.length; i++) {
         if (boneAnimations[i].boneName().equals(bone.name())) {
            return i;
         }
      }

      return -1;
   }

   public static AnimationPoint createFor(Animation animation, @Nullable EasingType easingOverride, LoopType loopType, double animTime) {
      animTime = Mth.clamp(animTime, 0.0, animation.length());
      return new AnimationPoint(animation, easingOverride, loopType, animTime, constructBoneArray(animation, animTime));
   }

   private static int[][][] constructBoneArray(Animation animation, double animTime) {
      BoneAnimation[] boneAnimations = animation.boneAnimations();
      int[][][] bones = new int[boneAnimations.length][3][3];

      for (int i = 0; i < boneAnimations.length; i++) {
         findBonePoints(boneAnimations[i], bones[i], animTime, false);
      }

      return bones;
   }

   private static void findBonePoints(BoneAnimation boneAnimation, int[][] bonePoints, double animTime, boolean reverse) {
      findKeyframePoints(boneAnimation.scaleKeyFrames(), bonePoints[AnimationPoint.Transform.SCALE.index], animTime, reverse);
      findKeyframePoints(boneAnimation.rotationKeyFrames(), bonePoints[AnimationPoint.Transform.ROTATION.index], animTime, reverse);
      findKeyframePoints(boneAnimation.positionKeyFrames(), bonePoints[AnimationPoint.Transform.TRANSLATION.index], animTime, reverse);
   }

   private static void findKeyframePoints(KeyframeStack keyframeStack, int[] axisPoints, double animTime, boolean reverse) {
      if (reverse) {
         axisPoints[AnimationPoint.Axis.X.index] = findKeyframePointReverse(keyframeStack.xKeyframes(), animTime, axisPoints[AnimationPoint.Axis.X.index]);
         axisPoints[AnimationPoint.Axis.Y.index] = findKeyframePointReverse(keyframeStack.yKeyframes(), animTime, axisPoints[AnimationPoint.Axis.Y.index]);
         axisPoints[AnimationPoint.Axis.Z.index] = findKeyframePointReverse(keyframeStack.zKeyframes(), animTime, axisPoints[AnimationPoint.Axis.Z.index]);
      } else {
         axisPoints[AnimationPoint.Axis.X.index] = findKeyframePointForward(keyframeStack.xKeyframes(), animTime, axisPoints[AnimationPoint.Axis.X.index]);
         axisPoints[AnimationPoint.Axis.Y.index] = findKeyframePointForward(keyframeStack.yKeyframes(), animTime, axisPoints[AnimationPoint.Axis.Y.index]);
         axisPoints[AnimationPoint.Axis.Z.index] = findKeyframePointForward(keyframeStack.zKeyframes(), animTime, axisPoints[AnimationPoint.Axis.Z.index]);
      }
   }

   private static int findKeyframePointForward(Keyframe[] keyframes, double animTime, int startingIndex) {
      if (keyframes.length == 0) {
         return -2;
      }

      if (keyframes[0].startTime() > animTime) {
         return -1;
      }

      for (int i = Math.max(0, startingIndex); i < keyframes.length; i++) {
         if (i + 1 < keyframes.length && keyframes[i + 1].startTime() >= animTime) {
            return i;
         }
      }

      return keyframes.length - 1;
   }

   private static int findKeyframePointReverse(Keyframe[] keyframes, double animTime, int startingIndex) {
      if (keyframes.length == 0) {
         return -2;
      }

      for (int i = Math.min(startingIndex, keyframes.length - 1); i >= 0; i--) {
         if (i - 1 >= 0 && keyframes[i - 1].startTime() <= animTime) {
            return i - 1;
         }
      }

      return -1;
   }

   public enum Axis {
      X(0, KeyframeStack::xKeyframes),
      Y(1, KeyframeStack::yKeyframes),
      Z(2, KeyframeStack::zKeyframes);

      public final int index;
      public final Function<KeyframeStack, Keyframe[]> framesFunction;

      Axis(int index, Function<KeyframeStack, Keyframe[]> framesFunction) {
         this.index = index;
         this.framesFunction = framesFunction;
      }

      public Keyframe[] keyframes(KeyframeStack stack) {
         return this.framesFunction.apply(stack);
      }
   }

   public enum Transform {
      SCALE(0, 1.0F, BoneAnimation::scaleKeyFrames),
      ROTATION(1, 0.0F, BoneAnimation::rotationKeyFrames),
      TRANSLATION(2, 0.0F, BoneAnimation::positionKeyFrames);

      public final int index;
      public final float defaultValue;
      public final Function<BoneAnimation, KeyframeStack> stackFunction;

      Transform(int index, float defaultValue, Function<BoneAnimation, KeyframeStack> stackFunction) {
         this.index = index;
         this.defaultValue = defaultValue;
         this.stackFunction = stackFunction;
      }

      public KeyframeStack keyframeStack(BoneAnimation boneAnimation) {
         return this.stackFunction.apply(boneAnimation);
      }
   }
}
