package com.geckolib.cache.animation;

import java.util.Map;
import org.jspecify.annotations.Nullable;

public record BakedAnimations(Map<String, Animation> animations) {
   public @Nullable Animation getAnimation(String name) {
      return this.animations.get(name);
   }
}
