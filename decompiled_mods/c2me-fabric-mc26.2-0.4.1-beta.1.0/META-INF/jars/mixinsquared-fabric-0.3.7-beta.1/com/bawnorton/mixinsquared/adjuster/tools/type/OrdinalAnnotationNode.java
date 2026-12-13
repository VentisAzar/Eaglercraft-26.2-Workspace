package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface OrdinalAnnotationNode extends MutableAnnotationNode {
   default int getOrdinal() {
      return this.<Integer>get("ordinal").orElse(-1);
   }

   default void setOrdinal(int ordinal) {
      this.set("ordinal", ordinal);
   }

   default OrdinalAnnotationNode withOrdinal(UnaryOperator<Integer> ordinal) {
      this.setOrdinal(ordinal.apply(this.getOrdinal()));
      return this;
   }
}
