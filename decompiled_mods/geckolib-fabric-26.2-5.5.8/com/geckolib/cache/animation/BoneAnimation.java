package com.geckolib.cache.animation;

import com.geckolib.loading.math.value.Variable;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;

public record BoneAnimation(String boneName, KeyframeStack rotationKeyFrames, KeyframeStack positionKeyFrames, KeyframeStack scaleKeyFrames) {
   public Set<Variable> getUsedVariables() {
      Set<Variable> usedVariables = new ReferenceOpenHashSet();
      usedVariables.addAll(this.rotationKeyFrames.getUsedVariables());
      usedVariables.addAll(this.positionKeyFrames.getUsedVariables());
      usedVariables.addAll(this.scaleKeyFrames.getUsedVariables());
      return usedVariables;
   }
}
