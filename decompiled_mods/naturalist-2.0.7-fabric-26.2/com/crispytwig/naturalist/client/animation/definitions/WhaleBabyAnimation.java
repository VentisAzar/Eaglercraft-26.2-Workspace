package com.crispytwig.naturalist.client.animation.definitions;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class WhaleBabyAnimation {
   public static final AnimationDefinition WHALE_BABY_TILT = Builder.withLength(0.0F).looping().build();
   public static final AnimationDefinition WHALE_BABY_SWIM_IDLE = Builder.withLength(8.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.92F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.posVec(0.0F, -1.05F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.posVec(0.0F, -1.16F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.375F, KeyframeAnimations.posVec(0.0F, -0.66F, 0.0F), Interpolations.LINEAR),
               new Keyframe(6.4583F, KeyframeAnimations.posVec(0.0F, 1.05F, 0.0F), Interpolations.LINEAR),
               new Keyframe(7.4583F, KeyframeAnimations.posVec(0.0F, 1.16F, 0.0F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.posVec(0.0F, 0.92F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.3F, -5.92F, 45.71F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(0.52F, -11.28F, 40.79F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(2.88F, -18.15F, 37.53F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(2.58F, -19.38F, 38.71F), Interpolations.LINEAR),
               new Keyframe(5.0F, KeyframeAnimations.degreeVec(0.26F, -15.46F, 42.94F), Interpolations.LINEAR),
               new Keyframe(6.4583F, KeyframeAnimations.degreeVec(-2.61F, -7.94F, 47.22F), Interpolations.LINEAR),
               new Keyframe(7.5417F, KeyframeAnimations.degreeVec(-2.83F, -5.5F, 46.86F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(-2.3F, -5.92F, 45.71F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 7.5F, -42.5F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-2.38F, 9.46F, -36.15F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.degreeVec(-2.99F, 12.99F, -34.54F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(-1.9F, 16.37F, -37.42F), Interpolations.LINEAR),
               new Keyframe(4.3333F, KeyframeAnimations.degreeVec(0.78F, 17.33F, -44.57F), Interpolations.LINEAR),
               new Keyframe(5.625F, KeyframeAnimations.degreeVec(2.87F, 13.95F, -50.16F), Interpolations.LINEAR),
               new Keyframe(6.625F, KeyframeAnimations.degreeVec(2.65F, 10.14F, -49.56F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(0.0F, 7.5F, -42.5F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-3.06F, 0.0F, 2.3F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-3.55F, 0.0F, 2.66F), Interpolations.LINEAR),
               new Keyframe(4.4167F, KeyframeAnimations.degreeVec(3.73F, 0.0F, -2.8F), Interpolations.LINEAR),
               new Keyframe(5.7917F, KeyframeAnimations.degreeVec(3.04F, 0.0F, -2.28F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(-3.06F, 0.0F, 2.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "jaw",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.875F, KeyframeAnimations.degreeVec(1.77F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 2.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(1.89F, 0.0F, 0.94F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(-3.7F, 0.0F, -1.85F), Interpolations.LINEAR),
               new Keyframe(4.875F, KeyframeAnimations.degreeVec(-3.09F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(7.5F, KeyframeAnimations.degreeVec(3.7F, 0.0F, 1.85F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 2.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "flip",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(3.83F, 0.0F, 1.29F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(4.88F, 0.0F, 2.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(2.55F, 0.0F, 1.3F), Interpolations.LINEAR),
               new Keyframe(4.2917F, KeyframeAnimations.degreeVec(-4.46F, 0.0F, -1.6F), Interpolations.LINEAR),
               new Keyframe(5.5F, KeyframeAnimations.degreeVec(-4.44F, 0.0F, -1.91F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(3.83F, 0.0F, 1.29F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_FLOP3 = Builder.withLength(4.0417F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-0.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-0.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(0.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-0.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(-0.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(0.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-0.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(-0.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-0.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.06F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 3.73F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 3.9F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 2.74F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 2.88F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 3.91F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.posVec(0.0F, 3.64F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 0.29F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.posVec(0.0F, 3.12F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.posVec(0.0F, 3.91F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 3.43F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.posVec(0.0F, 0.16F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.posVec(0.0F, 0.17F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, 3.17F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.posVec(0.0F, 3.94F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.posVec(0.0F, 3.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-3.61F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-3.61F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(-3.61F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(-3.61F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(0.62F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -13.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-2.6F, -13.0F, -17.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-9.7354F, -8.6572F, 22.5387F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(3.6412F, -12.4881F, -33.3985F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-4.48F, -12.77F, -34.77F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-9.31F, -10.71F, -6.12F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-7.2354F, -8.6572F, 22.5387F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(3.6412F, -12.4881F, -33.3985F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-3.88F, -12.77F, -34.77F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-9.01F, -10.71F, -6.11F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(-7.2354F, -8.6572F, 22.5387F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(3.6412F, -12.4881F, -33.3985F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-3.58F, -12.77F, -34.77F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(-8.58F, -10.9F, -8.72F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(-6.6354F, -8.6572F, 22.5387F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(3.6412F, -12.4881F, -33.3985F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(0.0F, -15.8F, 12.5F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(0.0F, -13.3F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 13.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-4.8F, 13.0F, 17.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-9.7354F, 8.6572F, -22.5387F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(3.6412F, 12.4881F, 33.3985F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-4.48F, 12.77F, 34.77F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-9.7354F, 8.6572F, -22.5387F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(3.6412F, 12.4881F, 33.3985F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-3.88F, 12.77F, 34.77F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(-9.7354F, 8.6572F, -22.5387F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(3.6412F, 12.4881F, 33.3985F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-3.58F, 12.77F, 34.77F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(-9.7354F, 8.6572F, -22.5387F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(3.6412F, 12.4881F, 33.3985F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(0.0F, 15.8F, -12.5F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(0.0F, 13.3F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(8.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(10.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(9.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-11.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-8.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(8.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(10.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(9.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(0.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-11.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-8.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(9.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(10.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(9.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(0.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(-11.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-8.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(9.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(10.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(9.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(0.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(-11.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-8.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(3.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(7.35F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.4F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.5F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -1.5F, 1.4F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.4F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.5F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.posVec(0.0F, -1.5F, 1.4F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.5F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.posVec(0.0F, -1.5F, 1.4F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.5F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.posVec(0.0F, -1.5F, 1.4F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.4F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(23.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-10.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-19.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(16.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(27.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-10.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-19.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(16.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(27.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(-10.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(-19.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(16.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(27.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(-10.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(-18.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(16.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(16.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-6.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(-9.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "flip",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(8.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(32.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(42.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(38.7F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-22.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-19.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(30.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(36.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(32.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(42.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(38.7F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-22.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-19.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(30.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(36.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(32.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(42.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(38.7F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(-22.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(-19.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(30.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(36.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(32.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(42.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(38.7F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(-22.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-19.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-2.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(30.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(36.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0417F, KeyframeAnimations.degreeVec(8.22F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_SWIM = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(21.14F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(14.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-21.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-22.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-19.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-12.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(15.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(21.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(22.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.degreeVec(19.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(12.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-15.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-21.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-22.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.degreeVec(-19.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(-12.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(15.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(21.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(22.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(21.14F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(1.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(-5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(-5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(1.85F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.77F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.98F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 0.91F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, 0.89F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.posVec(0.0F, -0.68F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.posVec(0.0F, -0.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.posVec(0.0F, 0.91F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.posVec(0.0F, 0.89F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, -0.77F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -22.5F, 10.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.53F, -22.5F, 10.95F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(3.17F, -22.5F, 14.89F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(3.86F, -22.5F, 25.74F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(2.44F, -22.5F, 32.42F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, -22.5F, 35.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-2.0F, -22.5F, 33.33F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-3.86F, -22.5F, 25.74F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-3.17F, -22.5F, 14.89F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-1.53F, -22.5F, 10.95F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(1.04F, -22.5F, 10.43F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(2.44F, -22.5F, 12.58F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(3.86F, -22.5F, 25.74F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(2.44F, -22.5F, 32.42F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, -22.5F, 35.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(-2.0F, -22.5F, 33.33F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(-3.86F, -22.5F, 25.74F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-3.17F, -22.5F, 14.89F), Interpolations.LINEAR),
               new Keyframe(3.9583F, KeyframeAnimations.degreeVec(-0.52F, -22.5F, 10.11F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, -22.5F, 10.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 22.5F, -10.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.53F, 22.5F, -10.95F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(3.17F, 22.5F, -14.89F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(3.86F, 22.5F, -25.74F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(2.44F, 22.5F, -32.42F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 22.5F, -35.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-2.0F, 22.5F, -33.33F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-3.86F, 22.5F, -25.74F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-3.17F, 22.5F, -14.89F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-1.53F, 22.5F, -10.95F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(1.04F, 22.5F, -10.43F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(2.44F, 22.5F, -12.58F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(3.86F, 22.5F, -25.74F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(2.44F, 22.5F, -32.42F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 22.5F, -35.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(-2.0F, 22.5F, -33.33F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(-3.86F, 22.5F, -25.74F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-3.17F, 22.5F, -14.89F), Interpolations.LINEAR),
               new Keyframe(3.9583F, KeyframeAnimations.degreeVec(-0.52F, 22.5F, -10.11F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 22.5F, -10.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-5.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(-5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(5.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(5.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(1.85F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-4.56F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-5.71F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.1F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "flip",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-15.39F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(24.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(33.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(39.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(43.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(44.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(42.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(37.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(30.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(9.74F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-24.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-33.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-39.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-43.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-44.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-42.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(-37.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-30.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.degreeVec(-9.74F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(24.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(33.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(39.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(43.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(44.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(42.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(37.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(30.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.degreeVec(9.74F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(-24.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(-33.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(-39.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-43.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-44.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-42.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(-37.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-30.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-15.39F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_SWIM3 = Builder.withLength(2.0F)
      .looping()
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(11.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(6.45F, 0.0F, 1.61F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-6.88F, 0.0F, 3.97F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-10.88F, 0.0F, 4.62F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-11.99F, 0.0F, 4.9F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-10.64F, 0.0F, 4.99F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(-3.61F, 0.0F, 4.48F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(6.88F, 0.0F, 3.04F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(10.88F, 0.0F, 1.91F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(11.99F, 0.0F, 0.98F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(11.28F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.77F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.98F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.54F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 0.91F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, 0.89F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -0.77F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFlipper",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -32.26F, 7.14F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.98F, -27.99F, 33.51F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-2.49F, -27.23F, 39.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2.77F, -27.01F, 39.92F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-2.97F, -27.19F, 36.38F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-2.94F, -28.16F, 26.01F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-2.26F, -31.15F, 6.49F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-1.67F, -33.1F, 0.93F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(-1.15F, -34.65F, 0.08F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-0.39F, -36.73F, 3.62F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, -37.74F, 7.14F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFlipper",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.93F, 31.0F, -7.14F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-2.97F, 27.42F, -33.51F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-2.98F, 27.02F, -39.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2.86F, 27.07F, -39.92F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-2.53F, 27.61F, -36.38F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-1.88F, 28.99F, -26.01F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-0.46F, 32.43F, -6.49F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(0.33F, 34.48F, -0.93F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.9F, 36.04F, -0.08F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(1.61F, 38.06F, -3.62F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(1.93F, 39.0F, -7.14F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(1.93F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-3.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-1.27F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(3.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(1.93F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.1F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "flip",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(14.1F, 0.0F, -3.83F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(14.77F, 0.0F, -4.92F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(12.65F, 0.0F, -4.88F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(6.93F, 0.0F, -3.69F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-9.64F, 0.0F, 1.71F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-14.64F, 0.0F, 4.22F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(-14.31F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-10.13F, 0.0F, 4.44F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(9.64F, 0.0F, -1.71F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(14.1F, 0.0F, -3.83F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_FLOP = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.posVec(0.0F, -0.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8F, KeyframeAnimations.posVec(0.0F, 5.44F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9F, KeyframeAnimations.posVec(0.0F, 4.85F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(0.4F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(2.4F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.scaleVec(1.0476F, 0.8098F, 1.0476F), Interpolations.LINEAR),
               new Keyframe(3.4F, KeyframeAnimations.scaleVec(1.0294F, 0.8824F, 1.0294F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.degreeVec(-3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.degreeVec(-10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8F, KeyframeAnimations.degreeVec(3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9F, KeyframeAnimations.degreeVec(10.11F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.58F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.74F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.42F), Interpolations.LINEAR),
               new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -21.26F), Interpolations.LINEAR),
               new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.76F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.58F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.74F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.24F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.42F), Interpolations.LINEAR),
               new Keyframe(1.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -21.26F), Interpolations.LINEAR),
               new Keyframe(1.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.76F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.58F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.74F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.24F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.42F), Interpolations.LINEAR),
               new Keyframe(2.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -21.26F), Interpolations.LINEAR),
               new Keyframe(2.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.76F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.58F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.74F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.24F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.42F), Interpolations.LINEAR),
               new Keyframe(3.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -21.26F), Interpolations.LINEAR),
               new Keyframe(3.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -16.76F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.58F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.74F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.42F), Interpolations.LINEAR),
               new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 21.26F), Interpolations.LINEAR),
               new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.76F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.58F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.74F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.24F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.42F), Interpolations.LINEAR),
               new Keyframe(1.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 21.26F), Interpolations.LINEAR),
               new Keyframe(1.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.76F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.58F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.74F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.24F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.42F), Interpolations.LINEAR),
               new Keyframe(2.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 21.26F), Interpolations.LINEAR),
               new Keyframe(2.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.76F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.58F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.74F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.24F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.42F), Interpolations.LINEAR),
               new Keyframe(3.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 21.26F), Interpolations.LINEAR),
               new Keyframe(3.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 16.76F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "flip",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3F, KeyframeAnimations.degreeVec(42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4F, KeyframeAnimations.degreeVec(26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8F, KeyframeAnimations.degreeVec(-42.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9F, KeyframeAnimations.degreeVec(-26.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_FLOP_UNBAKED = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-2.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail2",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "flip",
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
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition WHALE_BABY_FLOP_UB = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.posVec(0.0F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.posVec(0.0F, 0.37F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.posVec(0.0F, 1.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.posVec(0.0F, 5.5F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.posVec(0.0F, 5.34F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.posVec(0.0F, 5.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.posVec(0.0F, 4.63F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9583F, KeyframeAnimations.posVec(0.0F, 3.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 2.5F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.scaleVec(1.05F, 0.8F, 1.05F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.scaleVec(1.0483F, 0.8068F, 1.0483F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.scaleVec(1.0433F, 0.8268F, 1.0433F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.scaleVec(1.025F, 0.9F, 1.025F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-3.86F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-2.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(3.46F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(4.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(3.24F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-12.07F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-8.84F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(6.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(10.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "tail2",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(6.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(-15.06F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-18.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(-21.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(-22.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-22.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-20.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-16.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-6.95F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.76F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.93F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.65F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.79F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.24F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -22.07F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -19.35F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftFin",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.76F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.93F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.65F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.79F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.24F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.07F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 19.35F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "flip",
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
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0417F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.1667F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2083F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4167F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.4583F, KeyframeAnimations.degreeVec(11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-11.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.625F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.6667F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7083F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.7917F, KeyframeAnimations.degreeVec(-43.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.8333F, KeyframeAnimations.degreeVec(-38.97F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.875F, KeyframeAnimations.degreeVec(-31.82F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
}
