package com.geckolib.renderer.base;

import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.GeoBone;
import java.util.Optional;
import java.util.function.Consumer;

@FunctionalInterface
public interface BoneSnapshots {
   Optional<BoneSnapshot> get(String var1);

   default void ifPresent(String boneName, Consumer<BoneSnapshot> action) {
      this.get(boneName).ifPresent(action);
   }

   default BoneSnapshot get(GeoBone bone) {
      return bone.frameSnapshot != null ? bone.frameSnapshot : this.get(bone.name()).get();
   }
}
