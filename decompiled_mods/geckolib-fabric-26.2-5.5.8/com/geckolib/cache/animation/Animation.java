package com.geckolib.cache.animation;

import com.geckolib.animation.object.LoopType;
import com.geckolib.cache.animation.keyframeevent.CustomInstructionKeyframeData;
import com.geckolib.cache.animation.keyframeevent.ParticleKeyframeData;
import com.geckolib.cache.animation.keyframeevent.SoundKeyframeData;
import com.geckolib.loading.math.value.Variable;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus.Internal;

public class Animation {
   protected final String name;
   protected final double length;
   protected final LoopType loopType;
   protected final BoneAnimation[] boneAnimations;
   protected final Set<Variable> usedVariables;
   protected final Animation.KeyframeMarkers keyframeMarkers;

   public Animation(
      String name, double length, LoopType loopType, BoneAnimation[] boneAnimations, Set<Variable> usedVariables, Animation.KeyframeMarkers keyframeMarkers
   ) {
      this.name = name;
      this.length = length;
      this.loopType = loopType;
      this.boneAnimations = boneAnimations;
      this.usedVariables = usedVariables;
      this.keyframeMarkers = keyframeMarkers;
   }

   public String name() {
      return this.name;
   }

   public double length() {
      return this.length;
   }

   public LoopType loopType() {
      return this.loopType;
   }

   public BoneAnimation[] boneAnimations() {
      return this.boneAnimations;
   }

   public Set<Variable> usedVariables() {
      return this.usedVariables;
   }

   public Animation.KeyframeMarkers keyframeMarkers() {
      return this.keyframeMarkers;
   }

   public static Animation create(String name, double length, LoopType loopType, BoneAnimation[] boneAnimations, Animation.KeyframeMarkers keyframeMarkers) {
      Set<Variable> usedVariables = new ReferenceOpenHashSet();

      for (BoneAnimation boneAnimation : boneAnimations) {
         usedVariables.addAll(boneAnimation.getUsedVariables());
      }

      return new Animation(name, length, loopType, boneAnimations, new ReferenceArraySet(usedVariables), keyframeMarkers);
   }

   @Internal
   public static Animation generateWaitAnimation(double length) {
      return new Animation(
         "internal.wait",
         length,
         LoopType.PLAY_ONCE,
         new BoneAnimation[0],
         ReferenceOpenHashSet.of(),
         new Animation.KeyframeMarkers(new SoundKeyframeData[0], new ParticleKeyframeData[0], new CustomInstructionKeyframeData[0])
      );
   }

   public record KeyframeMarkers(SoundKeyframeData[] sounds, ParticleKeyframeData[] particles, CustomInstructionKeyframeData[] customInstructions) {
      public static final Animation.KeyframeMarkers EMPTY = new Animation.KeyframeMarkers(
         new SoundKeyframeData[0], new ParticleKeyframeData[0], new CustomInstructionKeyframeData[0]
      );

      public boolean isEmpty() {
         return this.sounds.length == 0 && this.particles.length == 0 && this.customInstructions.length == 0;
      }
   }
}
