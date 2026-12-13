package com.crispytwig.naturalist.client.animation.definitions;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;

public class OstrichBabyAnimation {
   public static final AnimationDefinition OSTRICH_BABY_IDLE = Builder.withLength(4.0F)
      .looping()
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
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.81F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.36F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.3F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.67F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.25F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.01F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.89F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.44F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.77F, -1.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.92F, -0.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.77F, 1.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_IDLE2 = Builder.withLength(4.0F)
      .looping()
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
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.81F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.36F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.3F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.67F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.25F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.01F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.89F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.44F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.77F, -15.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.92F, -14.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.77F, -13.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_IDLE3 = Builder.withLength(4.0F)
      .looping()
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
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.81F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.36F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.3F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.67F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.25F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.01F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.89F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.44F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.77F, 7.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.92F, 7.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.77F, 9.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_IDLE4 = Builder.withLength(4.0F)
      .looping()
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
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.81F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.36F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.3F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.67F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.25F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.01F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.89F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.44F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.77F, -21.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.92F, -20.53F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.77F, -19.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_IDLE5 = Builder.withLength(4.0F)
      .looping()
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
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.81F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.36F), Interpolations.LINEAR),
               new Keyframe(2.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.3F), Interpolations.LINEAR),
               new Keyframe(2.9583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.85F), Interpolations.LINEAR),
               new Keyframe(3.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.67F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.55F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.25F), Interpolations.LINEAR),
               new Keyframe(2.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.01F), Interpolations.LINEAR),
               new Keyframe(2.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.89F), Interpolations.LINEAR),
               new Keyframe(3.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.44F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.27F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-0.77F, 25.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.degreeVec(0.92F, 25.47F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.degreeVec(-0.77F, 27.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(3.25F, KeyframeAnimations.posVec(0.0F, -0.13F, 0.0F), Interpolations.LINEAR),
               new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.02F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_WALK = Builder.withLength(2.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.14F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(-0.12F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(-0.12F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.14F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(0.9959F, 1.0041F, 0.9959F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(0.9909F, 1.0091F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(0.9909F, 1.0091F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.scaleVec(0.9909F, 1.0091F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.09F, -0.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, -0.09F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.47F, -0.14F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.45F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.07F, 0.14F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 0.05F, -0.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, -0.47F, -0.14F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, -0.45F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 0.07F, 0.14F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 0.05F, -0.32F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.47F, -0.14F), Interpolations.LINEAR),
               new Keyframe(1.2917F, KeyframeAnimations.posVec(0.0F, -0.45F, 0.32F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.07F, 0.14F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.posVec(0.0F, 0.05F, -0.32F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, -0.47F, -0.14F), Interpolations.LINEAR),
               new Keyframe(1.7917F, KeyframeAnimations.posVec(0.0F, -0.45F, 0.32F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.posVec(0.0F, 0.07F, 0.14F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.09F, -0.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.39F, 0.04F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.22F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, -0.26F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.25F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, -0.26F, -0.05F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.25F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.posVec(0.0F, -0.26F, -0.05F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.posVec(0.0F, -0.34F, 0.25F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.01F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.5F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.87F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.5F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 1.16F, -0.71F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.5F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.87F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.5F), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, 1.16F, -0.71F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR)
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
               new Keyframe(0.75F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.0, 0.9438F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.scaleVec(1.0, 0.804F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.scaleVec(1.0, 0.7519F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.scaleVec(1.0, 0.7167F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.scaleVec(1.0, 0.7008F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.scaleVec(1.0, 0.7299F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.scaleVec(1.0, 0.7729F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.scaleVec(1.0, 0.8314F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.scaleVec(1.0, 0.978F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.3333F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4167F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5417F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.5833F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.625F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.5F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 1.16F, -0.71F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.5F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.87F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.5F), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, 1.16F, -0.71F), Interpolations.LINEAR),
               new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR),
               new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.5F), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.87F), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR)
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
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 0.7299F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.0, 0.7729F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(1.0, 0.8314F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.2083F, KeyframeAnimations.scaleVec(1.0, 0.978F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.75F, KeyframeAnimations.scaleVec(1.0, 0.9438F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.8333F, KeyframeAnimations.scaleVec(1.0, 0.804F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.875F, KeyframeAnimations.scaleVec(1.0, 0.7519F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.9167F, KeyframeAnimations.scaleVec(1.0, 0.7167F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.9583F, KeyframeAnimations.scaleVec(1.0, 0.7008F, 1.0), Interpolations.LINEAR),
               new Keyframe(2.0F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_WALK_UB = Builder.withLength(0.5F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.14F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.14F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.scaleVec(0.9959F, 1.0041F, 0.9959F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.scaleVec(1.0099F, 0.9901F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(0.9941F, 1.0059F, 0.9941F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.09F, -0.21F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, -0.09F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.47F, -0.14F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.45F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.07F, 0.14F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.09F, -0.21F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 5.88F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.81F, 0.0F, 4.07F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.62F, 0.0F, 8.09F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 9.95F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(1.83F, 0.0F, 9.14F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 5.88F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-0.81F, 0.0F, -4.07F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-1.62F, 0.0F, -8.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, -9.95F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-1.83F, 0.0F, -9.14F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, -5.88F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(1.18F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.18F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.39F, 0.04F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.22F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.01F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.5F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.71F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR)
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
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.7053F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(48.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(44.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(38.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-18.28F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(-24.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-28.64F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.1F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.5F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 1.16F, -0.71F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.1F, -1.0F), Interpolations.LINEAR)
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
               new Keyframe(0.25F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_RUN = Builder.withLength(1.1667F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(-0.06F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.16F, 0.21F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.23F, 0.29F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.05F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(-0.17F, 0.22F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(-0.23F, 0.29F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(-0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(-0.04F, -0.08F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.17F, 0.23F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.23F, 0.28F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.03F, -0.07F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(-0.17F, 0.23F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(-0.23F, 0.28F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(-0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(-0.01F, -0.05F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0118F, 0.9941F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(0.9901F, 1.0199F, 0.9901F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0091F, 0.9817F, 1.0091F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0041F, 0.9919F, 1.0041F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(0.9909F, 1.0183F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(0.9959F, 1.0081F, 0.9959F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.scaleVec(1.0091F, 0.9817F, 1.0091F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0041F, 0.9919F, 1.0041F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(0.9909F, 1.0183F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(0.9959F, 1.0081F, 0.9959F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(2.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(2.59F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(8.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(8.53F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(2.36F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(1.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(2.69F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(8.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(8.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(2.27F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(1.01F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(2.78F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(8.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(8.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(2.19F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(1.02F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.88F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(6.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(8.79F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(8.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(5.37F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.0F, 0.05F, 0.1F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 0.04F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, -0.33F, -0.23F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.49F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.29F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.0F, 0.05F, 0.09F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.posVec(0.0F, 0.03F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -0.35F, -0.22F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.48F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, -0.27F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.06F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(0.0F, 0.02F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -0.36F, -0.22F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -0.48F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.31F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 0.06F, 0.07F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.01F, -0.35F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, -0.37F, -0.21F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, -0.48F, 0.32F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.23F, 0.31F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.83F, 0.0F, 3.12F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(27.45F, 0.0F, -9.57F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(26.0F, 0.0F, -15.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(27.59F, 0.0F, -9.03F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(31.01F, 0.0F, 3.8F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(33.66F, 0.0F, 13.74F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(33.53F, 0.0F, 13.24F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(30.72F, 0.0F, 2.69F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(27.36F, 0.0F, -9.91F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(26.01F, 0.0F, -14.98F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.69F, 0.0F, -8.67F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(31.12F, 0.0F, 4.22F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(33.71F, 0.0F, 13.91F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(33.48F, 0.0F, 13.03F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(30.6F, 0.0F, 2.26F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(27.27F, 0.0F, -10.23F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(26.01F, 0.0F, -14.95F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.78F, 0.0F, -8.32F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(31.24F, 0.0F, 4.64F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(33.75F, 0.0F, 14.07F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(33.42F, 0.0F, 12.81F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(30.49F, 0.0F, 1.83F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(27.19F, 0.0F, -10.54F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(26.02F, 0.0F, -14.91F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(27.88F, 0.0F, -7.95F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(31.35F, 0.0F, 5.05F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(33.79F, 0.0F, 14.21F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(33.35F, 0.0F, 12.58F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(30.37F, 0.0F, 1.39F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.83F, 0.0F, -3.12F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(27.45F, 0.0F, 9.57F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(26.0F, 0.0F, 15.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(27.59F, 0.0F, 9.03F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(31.01F, 0.0F, -3.8F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(33.66F, 0.0F, -13.74F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(33.53F, 0.0F, -13.24F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(30.72F, 0.0F, -2.69F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(27.36F, 0.0F, 9.91F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(26.01F, 0.0F, 14.98F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.69F, 0.0F, 8.67F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(31.12F, 0.0F, -4.22F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(33.71F, 0.0F, -13.91F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(33.48F, 0.0F, -13.03F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(30.6F, 0.0F, -2.26F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(27.27F, 0.0F, 10.23F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(26.01F, 0.0F, 14.95F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.78F, 0.0F, 8.32F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(31.24F, 0.0F, -4.64F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(33.75F, 0.0F, -14.07F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(33.42F, 0.0F, -12.81F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(30.49F, 0.0F, -1.83F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(27.19F, 0.0F, 10.54F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(26.02F, 0.0F, 14.91F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(27.88F, 0.0F, 7.95F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(31.35F, 0.0F, -5.05F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(33.79F, 0.0F, -14.21F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(33.35F, 0.0F, -12.58F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(30.37F, 0.0F, -1.39F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-1.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-1.91F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(1.43F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-1.69F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-1.89F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.39F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-1.72F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-1.87F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(1.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-1.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-1.85F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.07F, -0.15F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(-0.04F, 0.02F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(-0.01F, -0.24F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.05F, 0.05F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.24F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.05F, 0.05F, 0.01F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -0.24F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.04F, 0.05F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, -0.24F, 0.24F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.08F, -0.11F, 0.23F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-16.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-4.81F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(11.34F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(29.22F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(45.26F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(56.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(60.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(55.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(44.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(28.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-16.49F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-19.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-3.89F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(12.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(30.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(46.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(56.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(59.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(55.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(43.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(26.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(9.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-6.59F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-16.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-19.93F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.42F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.62F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.4F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, 0.98F, 0.63F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 2.4F, 0.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 3.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.61F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 2.99F, -0.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 2.38F, -0.64F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 0.96F, -0.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.39F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.6F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.42F, 0.26F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 1.07F, 0.65F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 2.49F, 0.92F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 3.02F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.59F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 2.96F, -0.27F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 2.27F, -0.66F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, 0.87F, -0.92F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 0.37F, -1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 0.8609F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0, 0.8993F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 0.9578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.9731F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(1.0, 0.9115F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.8676F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(1.0, 0.8501F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0, 0.8626F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0, 0.9026F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 0.962F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.9688F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 0.908F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.0, 0.8656F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(1.0, 0.85F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0, 0.8644F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(60.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(56.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(44.81F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(28.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(10.78F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-5.26F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-16.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-15.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-4.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(11.91F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(29.79F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(45.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(56.49F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(59.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(55.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(43.89F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.52F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(9.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-6.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-16.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-19.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-15.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-3.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(13.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(30.91F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(46.59F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(56.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(59.93F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.98F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.62F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 3.0F, -0.23F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, 2.42F, -0.63F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.0F, -0.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.4F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.61F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 0.41F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 1.02F, 0.64F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 2.44F, 0.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 3.01F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.6F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 2.98F, -0.26F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 2.33F, -0.65F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 0.91F, -0.92F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 0.38F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.59F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 0.44F, 0.27F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 1.13F, 0.66F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, 2.53F, 0.92F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 3.03F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 0.8609F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0, 0.8993F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 0.9578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.9731F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(1.0, 0.9115F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.8676F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(1.0, 0.8501F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0, 0.8626F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0, 0.9026F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 0.962F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.9688F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 0.908F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.0, 0.8656F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(1.0, 0.85F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0, 0.8644F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_RUN_UB = Builder.withLength(1.1667F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.06F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(-0.23F, 0.29F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(-0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(-0.05F, -0.09F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.23F, 0.29F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.posVec(0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.04F, -0.08F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(-0.23F, 0.28F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.posVec(-0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(-0.03F, -0.07F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.posVec(0.21F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0208F, KeyframeAnimations.posVec(0.25F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.01F, -0.05F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.9941F, 1.0118F, 0.9941F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(0.9901F, 1.0199F, 0.9901F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.scaleVec(1.0091F, 0.9817F, 1.0091F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0041F, 0.9919F, 1.0041F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(0.9909F, 1.0183F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(0.9959F, 1.0081F, 0.9959F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.scaleVec(1.0091F, 0.9817F, 1.0091F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.scaleVec(1.0041F, 0.9919F, 1.0041F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(0.9909F, 1.0183F, 0.9909F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(0.9959F, 1.0081F, 0.9959F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.83F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(1.36F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(1.44F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(8.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(8.53F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(1.31F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(1.5F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(8.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(8.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(1.27F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(1.55F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(8.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(8.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.degreeVec(1.23F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9792F, KeyframeAnimations.degreeVec(1.61F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(8.79F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(8.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(5.37F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.2F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.posVec(0.0F, -0.1F, -0.32F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.21F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -0.29F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.1F, -0.21F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.posVec(0.0F, -0.12F, -0.32F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.21F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, -0.27F, 0.32F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.06F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.posVec(0.0F, 0.02F, -0.35F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, -0.49F, 0.08F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.posVec(0.0F, -0.42F, 0.35F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.posVec(0.0F, 0.06F, 0.07F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.01F, -0.35F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.09F), Interpolations.LINEAR),
               new Keyframe(1.1458F, KeyframeAnimations.posVec(0.0F, -0.41F, 0.35F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, -0.23F, 0.31F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.83F, 0.0F, 3.12F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(27.45F, 0.0F, -9.57F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(26.36F, 0.0F, -13.65F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(26.0F, 0.0F, -15.0F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(26.44F, 0.0F, -13.35F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(27.59F, 0.0F, -9.03F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(32.6F, 0.0F, 9.74F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(33.66F, 0.0F, 13.74F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(34.0F, 0.0F, 14.99F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(33.53F, 0.0F, 13.24F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.degreeVec(32.36F, 0.0F, 8.85F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(27.36F, 0.0F, -9.91F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(26.31F, 0.0F, -13.82F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(26.01F, 0.0F, -14.98F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(26.5F, 0.0F, -13.14F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.69F, 0.0F, -8.67F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(32.69F, 0.0F, 10.07F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(33.71F, 0.0F, 13.91F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(33.99F, 0.0F, 14.97F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(33.48F, 0.0F, 13.03F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(32.27F, 0.0F, 8.5F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(27.27F, 0.0F, -10.23F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(26.27F, 0.0F, -13.99F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(26.01F, 0.0F, -14.95F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(26.55F, 0.0F, -12.92F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.78F, 0.0F, -8.32F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(32.77F, 0.0F, 10.39F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(33.75F, 0.0F, 14.07F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.degreeVec(33.98F, 0.0F, 14.93F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(33.42F, 0.0F, 12.81F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(32.17F, 0.0F, 8.13F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(28.71F, 0.0F, -4.84F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(27.19F, 0.0F, -10.54F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.degreeVec(26.23F, 0.0F, -14.14F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(26.02F, 0.0F, -14.91F), Interpolations.LINEAR),
               new Keyframe(0.9792F, KeyframeAnimations.degreeVec(26.61F, 0.0F, -12.7F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(27.88F, 0.0F, -7.95F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(31.35F, 0.0F, 5.05F), Interpolations.LINEAR),
               new Keyframe(1.0625F, KeyframeAnimations.degreeVec(32.85F, 0.0F, 10.7F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(33.79F, 0.0F, 14.21F), Interpolations.LINEAR),
               new Keyframe(1.1042F, KeyframeAnimations.degreeVec(33.97F, 0.0F, 14.88F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(33.35F, 0.0F, 12.58F), Interpolations.LINEAR),
               new Keyframe(1.1458F, KeyframeAnimations.degreeVec(32.07F, 0.0F, 7.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(30.37F, 0.0F, 1.38F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.83F, 0.0F, -3.12F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(27.45F, 0.0F, 9.57F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(26.36F, 0.0F, 13.65F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(26.0F, 0.0F, 15.0F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(26.44F, 0.0F, 13.35F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(27.59F, 0.0F, 9.03F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(32.6F, 0.0F, -9.74F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(33.66F, 0.0F, -13.74F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(34.0F, 0.0F, -14.99F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(33.53F, 0.0F, -13.24F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.degreeVec(32.36F, 0.0F, -8.85F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(27.36F, 0.0F, 9.91F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(26.31F, 0.0F, 13.82F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(26.01F, 0.0F, 14.98F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(26.5F, 0.0F, 13.14F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(27.69F, 0.0F, 8.67F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(32.69F, 0.0F, -10.07F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(33.71F, 0.0F, -13.91F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(33.99F, 0.0F, -14.97F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(33.48F, 0.0F, -13.03F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(32.27F, 0.0F, -8.5F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(27.27F, 0.0F, 10.23F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(26.27F, 0.0F, 13.99F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(26.01F, 0.0F, 14.95F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(26.55F, 0.0F, 12.92F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.78F, 0.0F, 8.32F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(32.77F, 0.0F, -10.39F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(33.75F, 0.0F, -14.07F), Interpolations.LINEAR),
               new Keyframe(0.8125F, KeyframeAnimations.degreeVec(33.98F, 0.0F, -14.93F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(33.42F, 0.0F, -12.81F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(32.17F, 0.0F, -8.13F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(28.71F, 0.0F, 4.84F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(27.19F, 0.0F, 10.54F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.degreeVec(26.23F, 0.0F, 14.14F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(26.02F, 0.0F, 14.91F), Interpolations.LINEAR),
               new Keyframe(0.9792F, KeyframeAnimations.degreeVec(26.61F, 0.0F, 12.7F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(27.88F, 0.0F, 7.95F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(31.35F, 0.0F, -5.05F), Interpolations.LINEAR),
               new Keyframe(1.0625F, KeyframeAnimations.degreeVec(32.85F, 0.0F, -10.7F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(33.79F, 0.0F, -14.21F), Interpolations.LINEAR),
               new Keyframe(1.1042F, KeyframeAnimations.degreeVec(33.97F, 0.0F, -14.88F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(33.35F, 0.0F, -12.58F), Interpolations.LINEAR),
               new Keyframe(1.1458F, KeyframeAnimations.degreeVec(32.07F, 0.0F, -7.76F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(30.37F, 0.0F, -1.38F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.92F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(1.47F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2708F, KeyframeAnimations.degreeVec(-1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.degreeVec(-1.45F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(1.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(1.43F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6042F, KeyframeAnimations.degreeVec(-1.41F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(1.39F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(-1.99F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(-1.37F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1458F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-1.84F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.07F, -0.15F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(-0.04F, 0.02F, -0.05F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.posVec(-0.05F, -0.25F, 0.19F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.posVec(0.1F, 0.03F, 0.14F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.posVec(-0.07F, -0.06F, -0.04F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, -0.24F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.1F, 0.03F, 0.13F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.posVec(-0.08F, -0.07F, -0.03F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, -0.24F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.9375F, KeyframeAnimations.posVec(0.08F, 0.05F, 0.06F), Interpolations.LINEAR),
               new Keyframe(1.0625F, KeyframeAnimations.posVec(-0.1F, -0.23F, 0.07F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.08F, -0.11F, 0.23F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(-16.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(-4.81F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(11.34F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(29.22F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(45.26F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(56.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(60.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(55.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(44.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(28.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(10.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-5.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(-16.49F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(-19.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(-15.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(-3.89F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(12.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(30.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(46.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(56.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(59.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(55.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(43.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(26.95F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(9.09F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-6.59F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(-16.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(-19.93F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.42F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.62F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 0.4F, 0.23F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, 0.98F, 0.63F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 2.4F, 0.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 3.0F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.61F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 2.99F, -0.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 2.38F, -0.64F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 0.96F, -0.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 0.39F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.6F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.42F, 0.26F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 1.07F, 0.65F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 2.49F, 0.92F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 3.02F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.59F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 2.96F, -0.27F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 2.27F, -0.66F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, 0.87F, -0.92F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 0.37F, -1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 0.8609F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0, 0.8993F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 0.9578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.9731F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(1.0, 0.9115F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.8676F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(1.0, 0.8501F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0, 0.8626F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0, 0.9026F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 0.962F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.9688F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 0.908F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.0, 0.8656F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(1.0, 0.85F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0, 0.8644F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(60.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(56.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(44.81F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(28.66F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(10.78F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(-5.26F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-16.25F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(-15.75F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(-4.35F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(11.91F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(29.79F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(45.71F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(56.49F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(59.98F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(55.48F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(43.89F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(27.52F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(9.65F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(-6.15F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(-16.73F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(-19.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(-15.21F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.degreeVec(-3.42F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.degreeVec(13.05F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(30.91F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.degreeVec(46.59F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.degreeVec(56.96F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.degreeVec(59.93F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 2.98F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.62F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.posVec(0.0F, 3.0F, -0.23F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, 2.42F, -0.63F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.0F, -0.91F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, 0.4F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.61F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, 0.41F, 0.24F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 1.02F, 0.64F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 2.44F, 0.91F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.posVec(0.0F, 3.01F, 1.0F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.posVec(0.0F, 3.2F, 0.6F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 2.98F, -0.26F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.posVec(0.0F, 2.33F, -0.65F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.posVec(0.0F, 0.91F, -0.92F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, 0.38F, -1.0F), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.posVec(0.0F, 0.2F, -0.59F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.posVec(0.0F, 0.44F, 0.27F), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.posVec(0.0F, 1.13F, 0.66F), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, 2.53F, 0.92F), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.posVec(0.0F, 3.03F, 1.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightLeg",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 0.8609F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.scaleVec(1.0, 0.8993F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.scaleVec(1.0, 0.9578F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.scaleVec(1.0, 0.9731F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.scaleVec(1.0, 0.9115F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.0, 0.8676F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.scaleVec(1.0, 0.8501F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.scaleVec(1.0, 0.8626F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.0, 0.9026F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.scaleVec(1.0, 0.962F, 1.0), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.9583F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 0.9688F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 0.908F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.0833F, KeyframeAnimations.scaleVec(1.0, 0.8656F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.125F, KeyframeAnimations.scaleVec(1.0, 0.85F, 1.0), Interpolations.LINEAR),
               new Keyframe(1.1667F, KeyframeAnimations.scaleVec(1.0, 0.8644F, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_SIT_IDLE = Builder.withLength(0.0F)
      .looping()
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -3.8F, 1.6F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 66.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -61.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "skull",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_SIT = Builder.withLength(0.75F)
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.scaleVec(1.02F, 0.96F, 1.02F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(0.995F, 1.01F, 0.995F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -1.42F, 0.6F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -3.8F, 1.6F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.57F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -6.08F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.36F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.74F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.32F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 9.97F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 9.86F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.06F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.02F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.78F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.32F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.86F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.43F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.53F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.59F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.59F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -4.43F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.89F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.37F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 29.38F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 37.98F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 55.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 61.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.57F), Interpolations.LINEAR),
               new Keyframe(0.0208F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 6.08F), Interpolations.LINEAR),
               new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 9.36F), Interpolations.LINEAR),
               new Keyframe(0.0625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.62F), Interpolations.LINEAR),
               new Keyframe(0.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.74F), Interpolations.LINEAR),
               new Keyframe(0.1042F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.32F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.97F), Interpolations.LINEAR),
               new Keyframe(0.1458F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -9.86F), Interpolations.LINEAR),
               new Keyframe(0.1667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.06F), Interpolations.LINEAR),
               new Keyframe(0.1875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.02F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.78F), Interpolations.LINEAR),
               new Keyframe(0.2292F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 9.32F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.86F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.43F), Interpolations.LINEAR),
               new Keyframe(0.3125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.53F), Interpolations.LINEAR),
               new Keyframe(0.3333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.59F), Interpolations.LINEAR),
               new Keyframe(0.3542F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.59F), Interpolations.LINEAR),
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 4.43F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.89F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.37F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -29.38F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -37.98F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -55.32F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -61.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.25F, KeyframeAnimations.degreeVec(16.0F, 0.0F, 1.6F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, -0.7F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(9.0F, 0.0F, -0.4F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.2083F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_UNSIT = Builder.withLength(1.0417F)
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.02F, 0.96F, 1.02F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.scaleVec(0.995F, 1.01F, 0.995F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0417F, KeyframeAnimations.posVec(0.0F, -3.8F, 1.6F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.posVec(0.0F, -3.3F, 1.9F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.58F, 0.6F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.36F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.3F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -11.21F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.95F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.45F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 21.92F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.98F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.57F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.22F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -23.3F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.62F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -18.8F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.52F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.43F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 14.3F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.24F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 14.63F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.22F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.16F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.33F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -1.77F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.8F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.3958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.36F), Interpolations.LINEAR),
               new Keyframe(0.4167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.3F), Interpolations.LINEAR),
               new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 11.21F), Interpolations.LINEAR),
               new Keyframe(0.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.95F), Interpolations.LINEAR),
               new Keyframe(0.4792F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.45F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), Interpolations.LINEAR),
               new Keyframe(0.5208F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -21.92F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.98F), Interpolations.LINEAR),
               new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.79F), Interpolations.LINEAR),
               new Keyframe(0.5833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -10.57F), Interpolations.LINEAR),
               new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 15.22F), Interpolations.LINEAR),
               new Keyframe(0.6458F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 23.3F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.62F), Interpolations.LINEAR),
               new Keyframe(0.6875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 18.8F), Interpolations.LINEAR),
               new Keyframe(0.7083F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.52F), Interpolations.LINEAR),
               new Keyframe(0.7292F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.43F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -14.3F), Interpolations.LINEAR),
               new Keyframe(0.7708F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -17.24F), Interpolations.LINEAR),
               new Keyframe(0.7917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -14.63F), Interpolations.LINEAR),
               new Keyframe(0.8333F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.22F), Interpolations.LINEAR),
               new Keyframe(0.8542F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.16F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.33F), Interpolations.LINEAR),
               new Keyframe(0.8958F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 1.77F), Interpolations.LINEAR),
               new Keyframe(0.9167F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -0.8F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.degreeVec(-3.4F, 0.0F, -0.4F), Interpolations.LINEAR),
               new Keyframe(0.2917F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, -0.7F), Interpolations.LINEAR),
               new Keyframe(0.5F, KeyframeAnimations.degreeVec(16.0F, 0.0F, 1.6F), Interpolations.LINEAR),
               new Keyframe(0.6667F, KeyframeAnimations.degreeVec(10.3333F, 0.0F, 0.5333F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.degreeVec(3.1F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.875F, KeyframeAnimations.degreeVec(0.57F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(1.0417F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(
            Targets.POSITION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.5417F, KeyframeAnimations.posVec(0.0F, 0.3F, 0.0F), Interpolations.LINEAR),
               new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
            }
         )
      )
      .build();
   public static final AnimationDefinition OSTRICH_BABY_SLEEP = Builder.withLength(8.0F)
      .looping()
      .addAnimation(
         "root",
         new AnimationChannel(
            Targets.SCALE,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR),
               new Keyframe(2.1667F, KeyframeAnimations.scaleVec(1.0099F, 0.9802F, 1.0099F), Interpolations.LINEAR),
               new Keyframe(5.4167F, KeyframeAnimations.scaleVec(0.991F, 1.0179F, 0.991F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "body",
         new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "body",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -3.9F, 0.0F), Interpolations.LINEAR)})
      )
      .addAnimation(
         "leftWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 79.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 79.38F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 78.55F), Interpolations.LINEAR),
               new Keyframe(5.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 79.45F), Interpolations.LINEAR),
               new Keyframe(7.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 78.55F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 79.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "rightWing",
         new AnimationChannel(
            Targets.ROTATION,
            new Keyframe[]{
               new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -81.0F), Interpolations.LINEAR),
               new Keyframe(1.4583F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -81.38F), Interpolations.LINEAR),
               new Keyframe(3.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -80.55F), Interpolations.LINEAR),
               new Keyframe(5.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -81.45F), Interpolations.LINEAR),
               new Keyframe(7.2917F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -80.55F), Interpolations.LINEAR),
               new Keyframe(8.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -81.0F), Interpolations.LINEAR)
            }
         )
      )
      .addAnimation(
         "skull",
         new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(-1.8F, -2.7F, -0.5F), Interpolations.LINEAR)})
      )
      .build();
}
