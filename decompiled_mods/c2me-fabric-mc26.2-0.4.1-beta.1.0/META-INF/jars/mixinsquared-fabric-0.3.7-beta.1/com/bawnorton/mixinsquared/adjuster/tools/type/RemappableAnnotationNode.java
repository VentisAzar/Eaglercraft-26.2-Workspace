package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.AvailableSince;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface RemappableAnnotationNode extends MutableAnnotationNode {
   default boolean getRemap() {
      return this.<Boolean>get("remap").orElse(false);
   }

   default void setRemap(boolean remap) {
      this.set("remap", remap);
   }

   default RemappableAnnotationNode withRemap(UnaryOperator<Boolean> remap) {
      this.setRemap(remap.apply(this.getRemap()));
      return this;
   }

   @Internal
   void applyRefmap(UnaryOperator<String> var1);

   @Internal
   Consumer<RemappableAnnotationNode> getRemapper();

   @Internal
   void setRemapper(Consumer<RemappableAnnotationNode> var1);

   @AvailableSince("0.3.0-beta.1")
   default void applyRefmap() {
      Consumer<RemappableAnnotationNode> remapper = this.getRemapper();
      if (remapper != null) {
         remapper.accept(this);
      }
   }
}
