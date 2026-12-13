package com.crispytwig.naturalist.client.animation.definitions;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class DuckBabyAnimation {
   public static final AnimationDefinition DUCK_IDLE = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(1.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(2.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(-2.6F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(-2.69F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(1.5F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 0.2F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.125F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.2F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.17F, -1.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.82F, -0.38F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5F, KeyframeAnimations.degreeVec(-0.82F, 0.92F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.17F, 1.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.posVec(0.0F, -0.08F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.125F, KeyframeAnimations.posVec(0.0F, -0.28F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_WALK = Builder.withLength(1.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.05F, -0.15F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(0.9959F, 1.0041F, 0.9959F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(0.9901F, 1.0099F, 0.9901F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 10.0F, -7.61F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, 8.66F, -7.83F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.83F, 2.59F, -4.36F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.62F, -7.07F, 3.63F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.83F, -9.66F, 6.71F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-0.21F, -9.66F, 7.99F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(1.62F, -7.07F, 7.13F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.83F, -2.59F, 4.36F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-1.62F, 7.07F, -3.63F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-1.83F, 9.66F, -6.71F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, 10.0F, -7.61F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.06F, 0.11F, -0.15F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.04F, -0.1F, -0.1F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.1F, -0.04F, 0.25F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.1F, 0.04F, -0.25F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.1F, -0.04F, 0.25F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.06F, 0.11F, -0.15F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-28.08F, -10.0F, -18.66F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-27.39F, -9.83F, -17.07F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-25.4F, -9.33F, -15.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-18.08F, -7.5F, -10.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-2.9F, -3.71F, -2.93F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(6.07F, -1.46F, -0.34F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(9.24F, -0.67F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(11.24F, -0.17F, -0.34F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(11.92F, 0.0F, -1.34F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(11.24F, -0.17F, -2.93F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(9.24F, -0.67F, -5.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.92F, -2.5F, -10.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-13.25F, -6.29F, -17.07F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-22.22F, -8.54F, -19.66F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-25.4F, -9.33F, -20.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-27.39F, -9.83F, -19.66F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-28.08F, -10.0F, -18.66F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.6F, 0.0F, -1.3F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(-0.45F, 0.0F, -1.05F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(-0.01F, 0.0F, -0.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(-0.15F, 0.35F, -0.55F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.45F, 0.35F, -1.05F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(-0.6F, 0.0F, -1.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0, 0.9438F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0, 0.804F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 0.7519F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.7167F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(1.0, 0.7008F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(1.0, 0.7299F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0, 0.7729F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0, 0.8314F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 0.978F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(11.92F, 0.0F, 1.34F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(11.24F, 0.17F, 2.93F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(9.24F, 0.67F, 5.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.92F, 2.5F, 10.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-13.25F, 6.29F, 17.07F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-22.22F, 8.54F, 19.66F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-25.4F, 9.33F, 20.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-27.39F, 9.83F, 19.66F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-28.08F, 10.0F, 18.66F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-27.39F, 9.83F, 17.07F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-25.4F, 9.33F, 15.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-18.08F, 7.5F, 10.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-2.9F, 3.71F, 2.93F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(6.07F, 1.46F, 0.34F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(9.24F, 0.67F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(11.24F, 0.17F, 0.34F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(11.92F, 0.0F, 1.34F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.3F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.22F, 0.39F, -0.67F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.59F, 0.1F, -1.28F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.45F, 0.0F, -1.05F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, -0.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0, 0.7299F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 0.7729F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 0.8314F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0, 0.978F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0, 0.9438F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(1.0, 0.804F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.scaleVec(1.0, 0.7519F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0, 0.7167F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0, 0.7008F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, -9.4F, 2.78F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, -9.85F, 2.97F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, -7.66F, 2.36F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, -3.42F, 1.12F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 6.43F, -1.85F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 9.4F, -2.78F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.81F, 9.85F, -2.97F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.99F, 7.66F, -2.36F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.18F, 3.42F, -1.12F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-1.99F, -6.43F, 1.85F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, -9.4F, 2.78F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.1F, -0.03F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.28F, 0.05F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.12F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, -0.28F, 0.05F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -0.1F, -0.03F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_SWIM = Builder.withLength(0.5F)
      .looping()
      .addAnimation(
         "root", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 4.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-15.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-15.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.3F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.37F, -0.6F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.03F, -0.6F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-15.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-15.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.7F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.03F, -0.4F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.37F, -0.4F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.7F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(2.5F, -2.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(2.5F, 2.0F, 0.77F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(2.5F, -2.0F, 1.41F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 1.88F, -0.64F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 1.53F, -0.54F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, -1.88F, -0.3F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(0.0F, -1.53F, -0.17F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 1.88F, 0.09F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.01F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.06F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_SIT = Builder.withLength(1.2083F)
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-8.2F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-7.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.31F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.33F, 0.97F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.62F, 1.02F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -0.85F, 0.85F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.9F, 0.9F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(1.27F, -0.46F, 2.04F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(2.4612F, -1.8293F, 5.7405F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(3.4064F, -2.6907F, 2.4603F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(4.09F, -2.06F, -1.73F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(3.79F, -0.89F, -2.01F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(3.44F, 0.44F, -0.75F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.8982F, -0.2954F, 0.8027F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(2.95F, 0.35F, -1.84F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(2.9982F, 0.1047F, -1.9973F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_RUN = Builder.withLength(1.1667F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(11.5F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.05F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, -0.04F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0052F, 0.9519F, 1.0052F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0224F, 0.9594F, 1.0224F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0226F, 0.9977F, 1.0226F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0056F, 1.0377F, 1.0056F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(0.9844F, 1.0491F, 0.9844F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(0.975F, 1.0232F, 0.975F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(0.9846F, 0.9797F, 0.9846F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0059F, 0.9516F, 1.0059F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0227F, 0.9602F, 1.0227F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0223F, 0.9991F, 1.0223F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0049F, 1.0387F, 1.0049F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(0.9838F, 1.0488F, 0.9838F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(0.975F, 1.0219F, 0.975F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(0.9852F, 0.9783F, 0.9852F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0066F, 0.9512F, 1.0066F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.023F, 0.9611F, 1.023F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0219F, 1.0006F, 1.0219F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0042F, 1.0396F, 1.0042F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(0.9833F, 1.0485F, 0.9833F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.scaleVec(0.9751F, 1.0206F, 0.9751F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(0.9858F, 0.977F, 0.9858F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.scaleVec(1.0073F, 0.9509F, 1.0073F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0233F, 0.9621F, 1.0233F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0216F, 1.002F, 1.0216F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0035F, 1.0405F, 1.0035F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(0.9827F, 1.0481F, 0.9827F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(0.9751F, 1.0193F, 0.9751F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(0.9864F, 0.9758F, 0.9864F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.008F, 0.9507F, 1.008F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.83F, 9.0F, 6.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(2.45F, 8.1F, 5.4F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(1.0F, 5.58F, 3.72F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(2.59F, 1.95F, 1.3F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(8.66F, -5.68F, -3.79F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(8.53F, -8.16F, -5.44F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(5.72F, -9.0F, -6.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(2.36F, -8.04F, -5.36F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(1.01F, -5.48F, -3.65F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(2.69F, -1.82F, -1.21F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(8.71F, 5.79F, 3.86F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(8.48F, 8.21F, 5.47F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(5.6F, 9.0F, 6.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(2.27F, 7.98F, 5.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.01F, 5.37F, 3.58F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(2.78F, 1.69F, 1.13F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(8.75F, -5.88F, -3.92F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(8.42F, -8.26F, -5.51F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(5.49F, -8.99F, -5.99F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(2.19F, -7.92F, -5.28F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(1.02F, -5.27F, -3.51F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.88F, -1.56F, -1.04F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(6.35F, 2.46F, 1.64F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(8.79F, 5.98F, 3.99F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(8.35F, 8.31F, 5.54F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(5.37F, 8.98F, 5.99F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.17F, 0.13F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.19F, 0.4F, -0.2F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.15F, 0.36F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(-0.02F, 0.01F, 0.06F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(-0.1F, 0.01F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(-0.17F, 0.14F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.2F, 0.37F, 0.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(-0.14F, 0.35F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.02F, 0.0F, 0.07F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.11F, 0.01F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.17F, 0.16F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.19F, 0.4F, -0.22F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(0.14F, 0.35F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(-0.02F, 0.0F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.11F, 0.01F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(-0.17F, 0.17F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(-0.19F, 0.4F, -0.23F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(-0.14F, 0.34F, -0.35F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.03F, 0.0F, 0.09F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.11F, 0.02F, 0.32F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.17F, 0.18F, 0.31F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-10.64F, -10.0F, -18.66F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-18.78F, -9.5F, -15.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-19.17F, -8.1F, -11.45F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-11.73F, -6.08F, -6.99F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(2.05F, -3.85F, -3.14F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(19.42F, -1.84F, -0.65F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(36.9F, -0.47F, -0.04F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(51.01F, 0.0F, -1.41F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(58.92F, -0.53F, -4.5F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(59.05F, -1.96F, -8.69F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(51.38F, -3.99F, -13.15F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(37.43F, -6.22F, -16.97F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(20.0F, -8.21F, -19.4F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(2.57F, -9.56F, -19.95F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-11.38F, -10.0F, -18.51F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-19.05F, -9.44F, -15.37F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-18.92F, -7.99F, -11.16F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-11.01F, -5.94F, -6.72F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(3.1F, -3.71F, -2.93F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(20.58F, -1.73F, -0.55F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(37.95F, -0.41F, -0.07F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(51.73F, 0.0F, -1.57F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(59.17F, -0.6F, -4.75F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(58.78F, -2.07F, -8.98F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(50.64F, -4.13F, -13.42F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(36.38F, -6.36F, -17.17F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(18.84F, -8.32F, -19.49F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(1.53F, -9.62F, -19.91F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-12.08F, -9.99F, -18.35F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.3F, 0.4F, -1.4F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(-0.12F, 0.01F, -0.54F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(-0.01F, 0.23F, -0.07F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.02F, 0.58F, -0.07F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(-0.19F, 0.79F, -0.87F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(-0.29F, 0.56F, -1.34F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(-0.28F, 0.22F, -1.32F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(-0.11F, 0.01F, -0.52F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(-0.01F, 0.24F, -0.06F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(-0.02F, 0.59F, -0.08F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(-0.19F, 0.78F, -0.89F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(-0.29F, 0.55F, -1.35F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(-0.3F, 0.38F, -1.4F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 0.9908F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(1.0, 0.9265F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0, 0.8769F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0, 0.8518F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0, 0.8564F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0, 0.8897F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 0.9865F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0, 0.9227F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.scaleVec(1.0, 0.8744F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(1.0, 0.8512F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.scaleVec(1.0, 0.8578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0, 0.8927F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(50.64F, 0.0F, 1.34F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(58.78F, 0.5F, 4.38F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(59.17F, 1.9F, 8.55F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(51.73F, 3.92F, 13.01F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(37.95F, 6.15F, 16.86F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(20.58F, 8.16F, 19.35F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(3.1F, 9.53F, 19.96F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-11.01F, 10.0F, 18.59F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-18.92F, 9.47F, 15.5F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-19.05F, 8.04F, 11.31F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-11.38F, 6.01F, 6.85F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(2.57F, 3.78F, 3.03F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(20.0F, 1.79F, 0.6F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(37.43F, 0.44F, 0.05F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(51.38F, 0.0F, 1.49F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(59.05F, 0.56F, 4.63F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(58.92F, 2.01F, 8.84F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(51.01F, 4.06F, 13.28F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(36.9F, 6.29F, 17.07F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(19.42F, 8.27F, 19.45F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(2.05F, 9.59F, 19.93F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-11.73F, 10.0F, 18.43F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-19.17F, 9.4F, 15.25F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-18.78F, 7.93F, 11.02F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-10.64F, 5.87F, 6.58F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(3.62F, 3.64F, 2.83F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(21.16F, 1.68F, 0.51F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(38.47F, 0.38F, 0.09F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(52.08F, 0.01F, 1.65F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.3F, 0.4F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.12F, 0.79F, -0.86F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.01F, 0.57F, -1.33F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.02F, 0.22F, -1.33F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.19F, 0.01F, -0.53F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.29F, 0.24F, -0.06F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.28F, 0.58F, -0.08F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.11F, 0.79F, -0.88F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.01F, 0.56F, -1.34F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.02F, 0.21F, -1.32F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.19F, 0.02F, -0.51F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.29F, 0.25F, -0.05F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.3F, 0.42F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 0.9908F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(1.0, 0.9265F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.scaleVec(1.0, 0.8769F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0, 0.8518F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0, 0.8564F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0, 0.8897F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 0.9865F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0, 0.9227F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.scaleVec(1.0, 0.8744F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(1.0, 0.8512F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.scaleVec(1.0, 0.8578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0, 0.8927F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-11.85F, -8.46F, 3.06F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-9.52F, -6.27F, 3.88F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-6.04F, -2.83F, 3.92F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-4.05F, 1.17F, 3.17F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-5.06F, 4.95F, 1.8F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-8.3F, 7.73F, 0.06F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-11.32F, 8.97F, -1.69F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-11.81F, 8.41F, -3.1F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-9.41F, 6.18F, -3.89F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-5.94F, 2.71F, -3.91F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-4.03F, -1.3F, -3.14F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-5.14F, -5.05F, -1.74F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-8.42F, -7.79F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-11.38F, -8.98F, 1.74F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-11.77F, -8.36F, 3.14F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-9.3F, -6.08F, 3.91F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-5.84F, -2.58F, 3.89F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-4.02F, 1.43F, 3.1F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-5.22F, 5.16F, 1.69F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-8.53F, 7.86F, -0.06F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-11.44F, 8.98F, -1.8F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-11.73F, 8.31F, -3.17F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-9.19F, 5.98F, -3.92F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-5.74F, 2.46F, -3.88F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-4.01F, -1.56F, -3.06F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-5.31F, -5.27F, -1.64F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-8.65F, -7.92F, 0.12F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-11.5F, -8.99F, 1.85F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-11.69F, -8.26F, 3.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.07F, -0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(-0.08F, -0.25F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.05F, -0.15F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(-0.04F, -0.16F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.1F, -0.16F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(-0.08F, -0.25F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.08F, -0.2F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_SWIM_IDLE = Builder.withLength(4.0F)
      .looping()
      .addAnimation(
         "root", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 4.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(38.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(26.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-13.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-18.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.degreeVec(-18.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(-15.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(-6.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(32.56F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(37.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(39.74F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.3F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, 0.38F, -0.59F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.posVec(0.0F, 0.03F, -0.61F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.3F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-18.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-13.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(-3.27F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(34.94F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(39.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0417F, KeyframeAnimations.degreeVec(39.94F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.3333F, KeyframeAnimations.degreeVec(35.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.degreeVec(26.67F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.3333F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.5417F, KeyframeAnimations.degreeVec(-12.56F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.75F, KeyframeAnimations.degreeVec(-17.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.9167F, KeyframeAnimations.degreeVec(-19.74F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.7F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, 0.02F, -0.41F), Interpolations.LINEAR),
               new Keyframe(2.625F, KeyframeAnimations.posVec(0.0F, 0.37F, -0.39F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.7F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.0F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.64F), Interpolations.LINEAR),
               new Keyframe(3.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.99F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.64F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.01F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, -0.01F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_UNSIT = Builder.withLength(1.0F)
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-0.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-2.8F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-8.4F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-9.3F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-8.55F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-0.9F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.9F, 0.9F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.33F, 0.97F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.2F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.09F, -2.06F, -1.73F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(2.8064F, -2.6907F, 2.4603F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, -2.4F, -1.56F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-1.3032F, -2.285F, -3.1374F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-0.13F, -0.46F, 2.04F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition DUCK_SIT_IDLE = Builder.withLength(1.0F)
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.9F, 0.9F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(4.09F, -2.06F, -1.73F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition DUCK_SLEEP = Builder.withLength(8.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.9F, 0.9F), Interpolations.LINEAR)})
      )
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
         "neck",
         new AnimationChannel(
            Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.6171F, -21.3666F, 13.6507F), Interpolations.LINEAR)}
         )
      )
      .addAnimation(
         "neck",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.5F, -0.9F), Interpolations.LINEAR)})
      )
      .build();
}
