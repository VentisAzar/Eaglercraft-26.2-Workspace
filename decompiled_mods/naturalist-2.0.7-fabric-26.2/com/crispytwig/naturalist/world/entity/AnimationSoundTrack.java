package com.crispytwig.naturalist.world.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;

public final class AnimationSoundTrack {
   private final float lengthSeconds;
   private final boolean looping;
   private final List<AnimationSoundTrack.Cue> cues;

   private AnimationSoundTrack(float lengthSeconds, boolean looping, List<AnimationSoundTrack.Cue> cues) {
      this.lengthSeconds = lengthSeconds;
      this.looping = looping;
      this.cues = List.copyOf(cues);
   }

   public float lengthSeconds() {
      return this.lengthSeconds;
   }

   public boolean looping() {
      return this.looping;
   }

   public List<AnimationSoundTrack.Cue> cues() {
      return this.cues;
   }

   public static AnimationSoundTrack.Builder builder(float lengthSeconds, boolean looping) {
      return new AnimationSoundTrack.Builder(lengthSeconds, looping);
   }

   public static final class Builder {
      private final float lengthSeconds;
      private final boolean looping;
      private final List<AnimationSoundTrack.Cue> cues = new ArrayList<>();

      private Builder(float lengthSeconds, boolean looping) {
         this.lengthSeconds = lengthSeconds;
         this.looping = looping;
      }

      public AnimationSoundTrack.Builder at(float time, Supplier<SoundEvent> sound, float volume, float pitch) {
         return this.at(time, sound, entity -> volume, entity -> pitch);
      }

      public AnimationSoundTrack.Builder at(float time, Supplier<SoundEvent> sound, AnimationSoundTrack.SoundParam volume, AnimationSoundTrack.SoundParam pitch) {
         this.cues.add(new AnimationSoundTrack.Cue(time, sound, volume, pitch));
         return this;
      }

      public AnimationSoundTrack build() {
         return new AnimationSoundTrack(this.lengthSeconds, this.looping, this.cues);
      }
   }

   public record Cue(float time, Supplier<SoundEvent> sound, AnimationSoundTrack.SoundParam volume, AnimationSoundTrack.SoundParam pitch) {
   }

   @FunctionalInterface
   public interface SoundParam {
      float get(LivingEntity var1);
   }
}
