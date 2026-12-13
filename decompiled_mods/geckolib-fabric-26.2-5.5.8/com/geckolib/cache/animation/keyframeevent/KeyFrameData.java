package com.geckolib.cache.animation.keyframeevent;

import java.util.Objects;
import org.jspecify.annotations.Nullable;

public abstract class KeyFrameData {
   private final double animationTime;
   private final @Nullable String locatorName;

   public KeyFrameData(double time, @Nullable String locatorName) {
      this.animationTime = time;
      this.locatorName = locatorName;
   }

   public double getTime() {
      return this.animationTime;
   }

   public @Nullable String getLocatorName() {
      return this.locatorName;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof KeyFrameData other) ? false : this.animationTime == other.animationTime && Objects.equals(this.locatorName, other.locatorName);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.animationTime);
   }
}
