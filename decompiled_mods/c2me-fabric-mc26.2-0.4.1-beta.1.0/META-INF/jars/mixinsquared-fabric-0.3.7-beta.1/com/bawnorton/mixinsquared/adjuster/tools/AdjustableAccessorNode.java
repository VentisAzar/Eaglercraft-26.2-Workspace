package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableAccessorNode extends AdjustableAccessNode {
   public AdjustableAccessorNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableAccessorNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.ACCESSOR.desc());
      return new AdjustableAccessorNode(node);
   }

   public AdjustableAccessorNode withValue(UnaryOperator<String> value) {
      return (AdjustableAccessorNode)super.withValue(value);
   }
}
