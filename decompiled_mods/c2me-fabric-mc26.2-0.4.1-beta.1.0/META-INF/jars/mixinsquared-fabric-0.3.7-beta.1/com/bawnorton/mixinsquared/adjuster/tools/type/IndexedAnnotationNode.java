package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface IndexedAnnotationNode extends MutableAnnotationNode {
   default int getIndex() {
      return this.<Integer>get("index").orElse(-1);
   }

   default void setIndex(int index) {
      this.set("index", index);
   }

   default IndexedAnnotationNode withIndex(UnaryOperator<Integer> index) {
      this.setIndex(index.apply(this.getIndex()));
      return this;
   }
}
