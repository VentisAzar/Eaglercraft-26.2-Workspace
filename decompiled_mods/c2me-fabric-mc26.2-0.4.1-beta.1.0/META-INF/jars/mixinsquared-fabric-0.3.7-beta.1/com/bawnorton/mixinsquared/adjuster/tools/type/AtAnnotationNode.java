package com.bawnorton.mixinsquared.adjuster.tools.type;

import com.bawnorton.mixinsquared.adjuster.tools.AdjustableAtNode;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public interface AtAnnotationNode extends RemappableAnnotationNode {
   default AdjustableAtNode getAt() {
      return this.<AnnotationNode>get("at").map(node -> {
         AdjustableAtNode at = new AdjustableAtNode(node);
         at.setRemapper(this.getRemapper());
         return at;
      }).orElse(null);
   }

   default void setAt(AdjustableAtNode at) {
      this.set("at", at);
   }

   default AtAnnotationNode withAt(UnaryOperator<AdjustableAtNode> at) {
      this.setAt(at.apply(this.getAt()));
      return this;
   }

   @Internal
   @Override
   default void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withAt(at -> {
         at.applyRefmap(refmapApplicator);
         return at;
      });
   }
}
