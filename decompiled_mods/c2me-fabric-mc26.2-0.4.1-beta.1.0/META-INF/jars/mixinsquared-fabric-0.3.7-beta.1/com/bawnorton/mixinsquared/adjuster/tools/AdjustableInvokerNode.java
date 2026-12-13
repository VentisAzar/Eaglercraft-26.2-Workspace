package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableInvokerNode extends AdjustableAccessNode {
   public AdjustableInvokerNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableInvokerNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.INVOKER.desc());
      return new AdjustableInvokerNode(node);
   }

   public AdjustableInvokerNode withValue(UnaryOperator<String> value) {
      return (AdjustableInvokerNode)super.withValue(value);
   }
}
