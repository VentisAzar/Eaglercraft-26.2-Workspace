package com.bawnorton.mixinsquared.adjuster.tools.type;

import java.util.function.UnaryOperator;

public interface NthTargetAnnotationNode extends IndexedAnnotationNode, OrdinalAnnotationNode {
   default NthTargetAnnotationNode withOrdinal(UnaryOperator<Integer> ordinal) {
      return (NthTargetAnnotationNode)OrdinalAnnotationNode.super.withOrdinal(ordinal);
   }

   default NthTargetAnnotationNode withIndex(UnaryOperator<Integer> index) {
      return (NthTargetAnnotationNode)IndexedAnnotationNode.super.withIndex(index);
   }
}
