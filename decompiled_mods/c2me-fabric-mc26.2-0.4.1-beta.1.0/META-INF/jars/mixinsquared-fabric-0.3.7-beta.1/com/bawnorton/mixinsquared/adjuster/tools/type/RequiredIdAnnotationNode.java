package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface RequiredIdAnnotationNode extends MutableAnnotationNode {
   default String getId() {
      return this.<String>get("id").orElse(null);
   }

   default void setId(String id) {
      if (id == null) {
         throw new IllegalArgumentException("id cannot be null");
      }

      this.set("id", id);
   }

   default RequiredIdAnnotationNode withId(UnaryOperator<String> id) {
      this.setId(id.apply(this.getId()));
      return this;
   }
}
