package dev.imb11.sounds.api.config;

import dev.imb11.sounds.config.ModConfig;
import dev.imb11.sounds.config.SoundsConfig;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class ConfiguredSimpleSoundInstance extends SimpleSoundInstance {
   private final boolean showSubtitle;

   public ConfiguredSimpleSoundInstance(
      Identifier location,
      SoundSource source,
      float volume,
      float pitch,
      RandomSource random,
      boolean looping,
      int delay,
      Attenuation attenuation,
      double x,
      double y,
      double z,
      boolean relative,
      boolean subtitle
   ) {
      super(location, source, volume * SoundsConfig.get(ModConfig.class).globalVolume, pitch, random, looping, delay, attenuation, x, y, z, relative);
      this.showSubtitle = subtitle;
   }

   public static ConfiguredSimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
      return new ConfiguredSimpleSoundInstance(
         sound.location(), SoundSource.UI, volume, pitch, SoundInstance.createUnseededRandom(), false, 0, Attenuation.NONE, 0.0, 0.0, 0.0, true, false
      );
   }

   public boolean shouldPreventSubtitle() {
      return !this.showSubtitle;
   }
}
