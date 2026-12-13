package com.geckolib.cache.animation.keyframeevent;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class SoundKeyframeData extends KeyFrameData {
   private final String sound;

   public SoundKeyframeData(double time, String sound, @Nullable String locator) {
      super(time, locator);
      this.sound = sound;
   }

   public String getSound() {
      return this.sound;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.getTime(), this.sound);
   }
}
