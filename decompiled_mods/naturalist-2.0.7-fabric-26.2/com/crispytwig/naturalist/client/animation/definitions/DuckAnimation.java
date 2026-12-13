package com.crispytwig.naturalist.client.animation.definitions;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class DuckAnimation {
   public static final AnimationDefinition DUCK_IDLE = Builder.withLength(0.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 1.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 1.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.25F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition DUCK_WALK = Builder.withLength(2.0F)
      .looping()
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-14.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-12.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-4.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-7.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-14.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-15.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-12.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-5.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-4.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(-7.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-14.85F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.26F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(10.62F, 0.0F, 3.53F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(11.9F, 0.0F, -4.85F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(10.91F, 0.0F, -5.93F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(9.38F, 0.0F, -3.53F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(8.1F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(9.09F, 0.0F, 5.93F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(10.62F, 0.0F, 3.53F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(11.9F, 0.0F, -4.85F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(10.91F, 0.0F, -5.93F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(9.38F, 0.0F, -3.53F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(8.1F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(9.09F, 0.0F, 5.93F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(10.62F, 0.0F, 3.53F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.8F, -0.5F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 1.2F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.25F, -1.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 0.99F, -0.5F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, 1.2F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, -0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, 0.09F, 1.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(0.0F, 0.7F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.posVec(0.0F, 0.7F, 1.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "bowtie",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.2F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.8F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.2F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.8F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.2F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.8F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.2F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.8F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.25F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition DUCK_SWIM = Builder.withLength(2.0F)
      .looping()
      .addAnimation(
         "leftLeg",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 1.0F, 1.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 1.0F, 1.0F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition DUCK_FLAP = Builder.withLength(1.0F)
      .looping()
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, -90.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, -90.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.6042F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, -90.0F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, -90.0F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.9792F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, -6.03F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.35F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(-0.29F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(-1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.posVec(-1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.posVec(-0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.posVec(-0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.posVec(-1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.posVec(-1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.posVec(-0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.posVec(-0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.posVec(-1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.posVec(-1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.posVec(-0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.posVec(-0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.posVec(-1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.posVec(-1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(-0.35F, 0.0F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 90.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 90.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.6042F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 90.0F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 90.0F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.9792F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, 6.03F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.35F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.29F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.posVec(1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.posVec(0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.posVec(0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.posVec(1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.posVec(1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.posVec(0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.posVec(0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.posVec(1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.posVec(1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.posVec(0.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.posVec(0.46F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.posVec(1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.posVec(1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.35F, 0.0F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_HURT = Builder.withLength(0.25F)
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 2.0F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(2.0F, 0.0F, -3.46F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, -2.0F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 3.46F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, -90.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, -83.97F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, -67.5F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, -45.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, -22.5F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, -6.03F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.35F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(-0.29F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(-1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.posVec(-1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(-0.35F, 0.0F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(-15.0F, -5.95F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-15.0F, -7.83F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(-15.0F, -7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-15.0F, -5.35F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(-15.0F, -1.66F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-15.0F, 2.47F, 90.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(-15.0F, 5.95F, 83.97F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-15.0F, 7.83F, 67.5F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(-15.0F, 7.61F, 45.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-15.0F, 5.35F, 22.5F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(-15.0F, 1.66F, 6.03F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, -2.47F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.35F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.29F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(1.25F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.posVec(1.04F, 0.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.35F, 0.0F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "bowtie",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.64F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.04F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -14.27F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -14.67F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -11.15F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.64F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.04F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 14.27F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 14.67F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 11.15F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.64F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_SIT = Builder.withLength(0.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -5.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, -45.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 45.0F, 0.0F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition DUCK_SLEEP = Builder.withLength(8.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.scaleVec(1.0144F, 0.9713F, 1.0144F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.scaleVec(1.0083F, 0.9833F, 1.0083F), Interpolations.LINEAR),
               new Keyframe(5.4167F, KeyframeAnimations.scaleVec(0.9865F, 1.0269F, 0.9865F), Interpolations.LINEAR),
               new Keyframe(6.5F, KeyframeAnimations.scaleVec(0.9861F, 1.0277F, 0.9861F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -4.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(1.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(1.32F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9583F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(5.9583F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(7.9583F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-124.0633F, 24.1387F, -184.8042F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -1.1F), Interpolations.LINEAR)})
      )
      .build();
}
