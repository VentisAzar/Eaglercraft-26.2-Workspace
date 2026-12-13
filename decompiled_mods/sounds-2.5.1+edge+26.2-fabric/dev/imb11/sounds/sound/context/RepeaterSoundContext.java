package dev.imb11.sounds.sound.context;

import dev.imb11.sounds.api.config.ConfiguredSimpleSoundInstance;
import dev.imb11.sounds.api.context.DynamicSoundContext;
import net.minecraft.resources.Identifier;

public class RepeaterSoundContext implements DynamicSoundContext<Integer> {
   private static int num = 1;

   public static RepeaterSoundContext of() {
      return new RepeaterSoundContext();
   }

   public ConfiguredSimpleSoundInstance handleContext(Integer context, Identifier fallback, float pitch, float volume) {
      pitch = 0.2F + (context - 1) * 0.4F;
      return this.createSoundInstance(fallback, pitch, volume, true);
   }
}
