package com.crispytwig.naturalist.client.animation.definitions;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class TortoiseBabyAnimation {
   public static final AnimationDefinition TORTOISE_IDLE = Builder.withLength(2.6667F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.11F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-2.03F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(2.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(2.03F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-2.82F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.16F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.18F, 0.04F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.posVec(0.0F, 0.16F, -0.08F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition TORTOISE_WALK = Builder.withLength(2.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.23F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.5F, 0.06F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(3.5F, 0.08F, 4.83F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-0.23F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.5F, -0.06F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(3.5F, -0.08F, -4.83F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-0.23F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.03F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 0.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 0.35F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.03F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.47F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-2.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(2.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-2.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-1.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(2.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(1.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-2.82F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.16F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.17F, 0.02F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.16F, -0.08F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.17F, 0.02F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.16F, -0.08F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, 7.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-12.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-7.5F, -7.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(1.96F, -13.86F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(9.13F, -14.87F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(13.86F, -11.9F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(14.87F, -5.74F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(12.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(7.5F, 7.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-1.96F, 13.86F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-9.13F, 14.87F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-13.86F, 11.9F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-15.0F, 7.5F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.3F, 0.08F, -0.3F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.33F, -0.06F, -0.13F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.67F, 0.01F, 2.13F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.69F, 0.42F, 2.26F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.58F, 0.5F, 1.5F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.33F, 0.39F, -0.13F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.3F, 0.08F, -0.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(15.0F, 7.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(12.99F, 0.0F, 4.33F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(7.5F, -7.5F, 2.5F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-1.96F, -13.86F, -0.65F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-9.13F, -14.87F, -3.04F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-13.86F, -11.9F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-14.87F, -5.74F, -4.96F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-12.99F, 0.0F, -4.33F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-7.5F, 7.5F, -2.5F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(1.96F, 13.86F, 0.65F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(9.13F, 14.87F, 3.04F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(13.86F, 11.9F, 4.62F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(15.0F, 7.5F, 5.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.7F, 0.32F, 2.3F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(-0.67F, 0.46F, 2.13F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.33F, 0.39F, -0.13F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(-0.3F, 0.02F, -0.29F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(-0.36F, -0.09F, 0.08F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(-0.64F, -0.05F, 1.92F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(-0.7F, 0.32F, 2.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(11.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-0.1F, 1.73F, -6.93F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5.19F, 2.0F, -8.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-7.99F, 1.59F, -6.35F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-6.64F, 0.77F, -3.06F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.39F, -0.77F, 3.06F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(8.1F, -1.73F, 6.93F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(13.19F, -2.0F, 8.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(15.99F, -1.59F, 6.35F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(14.64F, -0.77F, 3.06F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(11.71F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.19F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.19F, -2.02F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.1F, -2.02F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -0.2F, -0.22F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.09F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, 0.14F, -0.45F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.19F, -1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.91F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-3.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(8.1F, -1.73F, 6.93F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(13.19F, -2.0F, 8.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(15.99F, -1.59F, 6.35F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(14.64F, -0.77F, 3.06F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(7.61F, 0.77F, -3.06F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-0.1F, 1.73F, -6.93F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-5.19F, 2.0F, -8.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-7.99F, 1.59F, -6.35F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-6.64F, 0.77F, -3.06F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-3.71F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.19F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.19F, 0.02F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.02F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.2F, -1.78F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, 0.15F, -2.09F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, -0.14F, -1.55F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -0.19F, -1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.scaleVec(1.0, 0.91F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition TORTOISE_RUN = Builder.withLength(1.3333F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(3.3F, 2.59F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(3.28F, -1.33F, 1.15F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(3.21F, -4.15F, 2.12F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(2.89F, -5.4F, 2.77F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(2.72F, -4.79F, 1.15F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(2.7F, -3.39F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(2.72F, 0.53F, -1.15F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(2.79F, 3.35F, -2.12F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(3.11F, 4.6F, -2.77F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(3.28F, 3.99F, -1.15F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(3.3F, 2.59F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(3.28F, -1.33F, 1.15F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(3.21F, -4.15F, 2.12F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(2.89F, -5.4F, 2.77F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(2.72F, -4.79F, 1.15F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.7F, -3.39F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(2.72F, 0.53F, -1.15F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(2.79F, 3.35F, -2.12F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(3.11F, 4.6F, -2.77F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(3.28F, 3.99F, -1.15F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(3.3F, 2.59F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.04F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.0F, -0.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.04F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.04F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(0.0F, -0.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, -0.18F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, -0.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, 0.04F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.88F, -3.39F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-1.81F, 0.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-0.68F, 3.35F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.88F, 4.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.81F, 4.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-0.85F, 3.99F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-1.88F, 2.59F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.81F, -1.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-0.68F, -4.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(1.88F, -5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(1.81F, -5.4F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-0.85F, -4.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-1.88F, -3.39F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-1.81F, 0.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-0.68F, 3.35F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(1.88F, 4.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(1.81F, 4.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-0.85F, 3.99F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.88F, 2.59F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-1.81F, -1.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-0.68F, -4.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(1.88F, -5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(1.81F, -5.4F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-0.85F, -4.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-1.88F, -3.39F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.11F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.11F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.11F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.08F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.11F, -0.08F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.08F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, 0.11F, -0.08F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-29.57F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-28.0F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-23.37F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(3.97F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(8.19F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(9.64F, -4.83F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(9.57F, -2.5F, -5.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(8.0F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(3.37F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-23.97F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-28.19F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-29.64F, 4.83F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-29.57F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-28.0F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-23.37F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(3.97F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(8.19F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(9.64F, -4.83F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(9.57F, -2.5F, -5.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(8.0F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(3.37F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-23.97F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-28.19F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(-29.64F, 4.83F, 3.54F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-29.57F, 2.5F, 5.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.3F, 0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.36F, -0.08F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.5F, -0.2F, 1.19F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.7F, 0.2F, 1.39F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.64F, 0.48F, 1.17F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.5F, 0.6F, 0.21F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.3F, 0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.36F, -0.08F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.5F, -0.2F, 1.19F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.7F, 0.2F, 1.39F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.64F, 0.48F, 1.17F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.5F, 0.6F, 0.21F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.3F, 0.2F, 0.01F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(9.57F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(8.0F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(3.37F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-23.97F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-28.19F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-29.64F, -4.83F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-29.57F, -2.5F, -5.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-28.0F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-23.37F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(3.97F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(8.19F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(9.64F, 4.83F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(9.57F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(8.0F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(3.37F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-23.97F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-28.19F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-29.64F, -4.83F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-29.57F, -2.5F, -5.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-28.0F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-23.37F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(3.97F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(8.19F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(9.64F, 4.83F, 3.54F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(9.57F, 2.5F, 5.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.3F, 0.2F, 1.39F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(-0.36F, 0.38F, 1.17F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(-0.5F, 0.45F, 0.21F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.7F, 0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(-0.64F, 0.02F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(-0.5F, -0.05F, 1.19F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(-0.3F, 0.2F, 1.39F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(-0.36F, 0.38F, 1.17F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.5F, 0.45F, 0.21F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(-0.7F, 0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(-0.64F, 0.02F, 0.23F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(-0.5F, -0.05F, 1.19F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(-0.3F, 0.2F, 1.39F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(14.28F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(13.1F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(9.63F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-10.88F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-14.05F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-15.4F, -3.97F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-13.9F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-10.43F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.08F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(13.25F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(14.6F, 3.97F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(13.1F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(9.63F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-10.88F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-14.05F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-15.4F, -3.97F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-13.9F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-10.43F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(10.08F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(13.25F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(14.6F, 3.97F, 4.62F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(14.28F, 2.5F, 5.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.57F, 0.1F, 0.1F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.56F, 0.32F, -0.11F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.43F, 0.4F, -0.78F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.21F, 0.15F, -0.84F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.24F, 0.08F, -0.69F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.37F, 0.0F, -0.02F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.59F, 0.25F, 0.04F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.56F, 0.32F, -0.11F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.43F, 0.4F, -0.78F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.21F, 0.15F, -0.84F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.24F, 0.08F, -0.69F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.posVec(0.37F, 0.0F, -0.02F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.57F, 0.1F, 0.1F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.08F, 2.5F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-13.9F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-10.43F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(10.08F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(13.25F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(14.6F, -3.97F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(13.1F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(9.63F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-10.88F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-14.05F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.4F, 3.97F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-13.9F, 0.65F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-10.43F, -1.29F, 3.54F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(10.08F, -4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(13.25F, -4.96F, -1.91F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(14.6F, -3.97F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(13.1F, -0.65F, -4.62F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(9.63F, 1.29F, -3.54F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-10.88F, 4.33F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-14.05F, 4.96F, 1.91F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-15.4F, 3.97F, 4.62F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-15.08F, 2.5F, 5.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.23F, 0.3F, -0.9F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(-0.24F, 0.08F, -0.69F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(-0.37F, 0.0F, -0.02F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(-0.59F, 0.25F, 0.04F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(-0.56F, 0.32F, -0.11F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(-0.43F, 0.4F, -0.78F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(-0.21F, 0.15F, -0.84F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(-0.24F, 0.08F, -0.69F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(-0.37F, 0.0F, -0.02F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(-0.59F, 0.25F, 0.04F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(-0.56F, 0.32F, -0.11F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.posVec(-0.43F, 0.4F, -0.78F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(-0.23F, 0.3F, -0.9F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition TORTOISE_SIT_IDLE = Builder.withLength(0.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.6F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(61.2021F, 31.4679F, -43.8471F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.7F, -0.9F, -0.4F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(61.2021F, -31.4679F, 43.8471F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(-0.7F, -0.9F, -0.3F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(47.4498F, 22.8524F, -25.7635F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(47.4498F, -22.8524F, 25.7635F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition TORTOISE_SIT = Builder.withLength(0.625F)
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-0.9643F, 0.1186F, -0.2378F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-0.96F, 0.12F, -0.24F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.04F, 0.12F, -0.24F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-0.96F, 0.12F, -0.24F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -0.6F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(5.39F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(11.13F, 5.72F, -7.97F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(54.94F, 28.25F, -39.36F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(61.2021F, 31.4679F, -43.8471F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.13F, -0.16F, -0.07F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.63F, -0.81F, -0.36F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.7F, -0.9F, -0.4F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(11.13F, -5.72F, 7.97F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(54.94F, -28.25F, 39.36F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(61.2021F, -31.4679F, 43.8471F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(-0.13F, -0.16F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(-0.63F, -0.81F, -0.27F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.7F, -0.9F, -0.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(8.63F, 4.15F, -4.68F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(42.6F, 20.51F, -23.13F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(47.4498F, 22.8524F, -25.7635F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.72F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(8.63F, -4.15F, 4.68F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(42.6F, -20.51F, 23.13F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(47.4498F, -22.8524F, 25.7635F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, -0.72F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-8.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-0.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition TORTOISE_UNSIT = Builder.withLength(0.875F)
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-0.96F, 0.12F, -0.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-0.9643F, 0.1186F, -0.2378F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -0.7F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, -0.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skullRot",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(5.39F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(1.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(61.2021F, 31.4679F, -43.8471F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(54.94F, 28.25F, -39.36F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(11.13F, 5.72F, -7.97F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.7F, -0.9F, -0.4F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.63F, -0.81F, -0.36F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.35F, 0.75F, -0.2F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.13F, -0.16F, -0.07F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(61.2021F, -31.4679F, 43.8471F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(54.94F, -28.25F, 39.36F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(11.13F, -5.72F, 7.97F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.7F, -0.9F, -0.3F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(-0.63F, -0.81F, -0.27F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(-0.38F, 0.52F, -0.16F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(-0.13F, -0.16F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(47.4498F, 22.8524F, -25.7635F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(42.6F, 20.51F, -23.13F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(8.63F, 4.15F, -4.68F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, -0.72F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 0.46F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(47.4498F, -22.8524F, 25.7635F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(42.6F, -20.51F, 23.13F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(8.63F, -4.15F, 4.68F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.8F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, -0.72F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-0.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-8.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition TORTOISE_LOOK_AT_TARGET = Builder.withLength(0.0F).looping().build();
   public static final AnimationDefinition TORTOISE_SLEEP = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.9587F, 6.999F, -0.1265F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "left_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.8F, -1.5F, 0.06F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(-0.8F, -1.5F, -0.1F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(-0.8F, -1.5F, 0.06F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-87.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "right_arm",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.4F, -1.3F, 0.06F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(0.4F, -1.3F, -0.1F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.4F, -1.3F, 0.06F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(77.7052F, 12.0611F, -1.0133F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "left_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.8F, -1.2F, 0.44F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(-0.8F, -1.2F, 0.6F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(-0.8F, -1.2F, 0.44F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(77.7052F, -12.0611F, 1.0133F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "right_leg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.8F, -1.3F, 0.44F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(0.8F, -1.3F, 0.6F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.8F, -1.3F, 0.44F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -1.1F, 0.1F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.posVec(0.0F, -1.1F, -0.08F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, -1.1F, 0.1F), Interpolations.LINEAR)
            }
         )
      )
      .build();
}
