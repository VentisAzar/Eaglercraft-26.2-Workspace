package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface OrderAnnotationNode extends MutableAnnotationNode {
   default Integer getOrder() {
      return this.<Integer>get("order").orElse(1000);
   }

   default void setOrder(int order) {
      this.set("order", order);
   }

   default OrderAnnotationNode withOrder(UnaryOperator<Integer> order) {
      this.setOrder(order.apply(this.getOrder()));
      return this;
   }
}
