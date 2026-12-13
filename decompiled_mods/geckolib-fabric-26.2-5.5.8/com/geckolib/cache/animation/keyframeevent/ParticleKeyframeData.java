package com.geckolib.cache.animation.keyframeevent;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class ParticleKeyframeData extends KeyFrameData {
   private final String effect;

   public ParticleKeyframeData(double time, String effect, @Nullable String locator) {
      super(time, locator);
      this.effect = effect;
   }

   public String getEffect() {
      return this.effect;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.getTime(), this.effect, this.getLocatorName());
   }
}
