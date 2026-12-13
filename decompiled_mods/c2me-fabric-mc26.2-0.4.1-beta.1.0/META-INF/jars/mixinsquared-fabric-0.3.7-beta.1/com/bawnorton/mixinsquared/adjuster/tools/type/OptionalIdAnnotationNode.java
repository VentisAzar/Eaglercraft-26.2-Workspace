package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface OptionalIdAnnotationNode extends MutableAnnotationNode {
   default String getId() {
      return this.<String>get("id").orElse("");
   }

   default void setId(String id) {
      this.set("id", id);
   }

   default OptionalIdAnnotationNode withId(UnaryOperator<String> id) {
      this.setId(id.apply(this.getId()));
      return this;
   }
}
