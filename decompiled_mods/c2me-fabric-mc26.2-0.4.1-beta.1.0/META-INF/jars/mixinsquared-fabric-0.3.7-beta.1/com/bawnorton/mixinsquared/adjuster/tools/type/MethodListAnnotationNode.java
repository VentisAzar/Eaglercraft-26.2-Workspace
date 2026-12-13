package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface MethodListAnnotationNode extends RemappableAnnotationNode {
   default List<String> getMethod() {
      return this.<ArrayList<String>>get("method").orElse(new ArrayList<>());
   }

   default void setMethod(List<String> method) {
      this.set("method", method);
   }

   default MethodListAnnotationNode withMethod(UnaryOperator<List<String>> method) {
      this.setMethod(method.apply(this.getMethod()));
      return this;
   }

   @Internal
   @Override
   default void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withMethod(methods -> {
         List<String> newMethods = new ArrayList<>(methods.size());

         for (String method : methods) {
            newMethods.add(refmapApplicator.apply(method));
         }

         return newMethods;
      });
   }
}
