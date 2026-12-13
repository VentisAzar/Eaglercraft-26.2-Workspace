package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface PrintableAnnotationNode extends MutableAnnotationNode {
   default boolean getPrint() {
      return this.<Boolean>get("print").orElse(false);
   }

   default void setPrint(boolean print) {
      this.set("print", print);
   }

   default PrintableAnnotationNode withPrint(UnaryOperator<Boolean> print) {
      this.setPrint(print.apply(this.getPrint()));
      return this;
   }
}
