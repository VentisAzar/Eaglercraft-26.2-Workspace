package com.crispytwig.naturalist.world.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;

public final class AnimationSoundPlayer {
   private static final float NOT_PLAYING = -1.0F;
   private static final float BEFORE_FIRST_CUE = -1.0E-4F;
   private final List<AnimationSoundPlayer.Entry> entries = new ArrayList<>();

   public AnimationSoundPlayer add(AnimationState state, AnimationSoundTrack track) {
      this.entries.add(new AnimationSoundPlayer.Entry(state, track));
      return this;
   }

   public void tick(LivingEntity entity) {
      for (AnimationSoundPlayer.Entry entry : this.entries) {
         entry.tick(entity);
      }
   }

   private static final class Entry {
      private final AnimationState state;
      private final AnimationSoundTrack track;
      private float lastSeconds = -1.0F;

      private Entry(AnimationState state, AnimationSoundTrack track) {
         this.state = state;
         this.track = track;
      }

      private void tick(LivingEntity entity) {
         if (!this.state.isStarted()) {
            this.lastSeconds = -1.0F;
         } else {
            long millis = this.state instanceof SmoothAnimationState smooth ? smooth.getAccumulatedTime() : this.state.getTimeInMillis(entity.tickCount);
            float now = (float)millis / 1000.0F;
            float previous = this.lastSeconds;
            this.lastSeconds = now;
            if (previous == -1.0F || now < previous) {
               previous = -1.0E-4F;
            }

            if (!(now <= previous)) {
               for (AnimationSoundTrack.Cue cue : this.track.cues()) {
                  if (this.crossed(cue.time(), previous, now)) {
                     this.play(entity, cue);
                  }
               }
            }
         }
      }

      private boolean crossed(float cueTime, float previous, float now) {
         if (this.track.looping()) {
            float length = this.track.lengthSeconds();
            return length <= 0.0F ? false : Mth.floor((now - cueTime) / length) > Mth.floor((previous - cueTime) / length);
         } else {
            return previous < cueTime && cueTime <= now;
         }
      }

      private void play(LivingEntity entity, AnimationSoundTrack.Cue cue) {
         entity.level()
            .playLocalSound(
               entity.getX(),
               entity.getY(),
               entity.getZ(),
               cue.sound().get(),
               entity.getSoundSource(),
               cue.volume().get(entity),
               cue.pitch().get(entity),
               false
            );
      }
   }
}
