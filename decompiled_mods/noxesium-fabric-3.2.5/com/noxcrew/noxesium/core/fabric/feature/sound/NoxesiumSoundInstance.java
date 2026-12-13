package com.noxcrew.noxesium.core.fabric.feature.sound;

import com.noxcrew.noxesium.core.fabric.mixin.feature.sound.ChannelExt;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.platform.modcommon.impl.GameEnums;
import net.kyori.adventure.sound.Sound.Source;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3fc;
import org.lwjgl.openal.AL10;

public class NoxesiumSoundInstance extends AbstractTickableSoundInstance {
   private final float startOffset;
   private VolumeInterpolation volumeInterpolation;

   public NoxesiumSoundInstance(
      Key sound, Source soundSource, Vector3fc initialPosition, float volume, float pitch, float offset, boolean looping, boolean attenuation
   ) {
      super(
         SoundEvent.createVariableRangeEvent(Identifier.parse(sound.asString())),
         (SoundSource)GameEnums.SOUND_SOURCE.toMinecraft(soundSource),
         SoundInstance.createUnseededRandom()
      );
      this.x = initialPosition.x();
      this.y = initialPosition.y();
      this.z = initialPosition.z();
      this.volume = volume;
      this.pitch = pitch;
      this.looping = looping;
      this.startOffset = offset;
      if (attenuation) {
         this.attenuation = Attenuation.LINEAR;
      } else {
         this.attenuation = Attenuation.NONE;
      }
   }

   public float getStartOffset() {
      return this.startOffset;
   }

   public boolean canStartSilent() {
      return true;
   }

   public final void tick() {
      if (this.volumeInterpolation != null) {
         Float newVolume = this.volumeInterpolation.tick();
         if (newVolume == null) {
            this.volumeInterpolation = null;
         } else {
            this.volume = newVolume;
         }
      }

      this.tickSound();
   }

   protected void tickSound() {
   }

   public void setVolume(float volume, Optional<Float> startVolume, int ticks) {
      if (ticks <= 0) {
         this.volume = volume;
      } else {
         this.volumeInterpolation = new VolumeInterpolation(startVolume.orElse(this.volume), volume, ticks);
      }
   }

   public void applyStartOffset(ChannelHandle channelHandle, int bufferedSeconds) {
      channelHandle.execute(channel -> AL10.alSourcef(((ChannelExt)channel).getSource(), 4132, this.startOffset - bufferedSeconds));
   }
}
