package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableExpressionsNode extends AdjustableAnnotationNode {
   public AdjustableExpressionsNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableExpressionsNode defaultNode(List<AdjustableExpressionNode> value) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.EXPRESSIONS.desc());
      AdjustableExpressionsNode defaultNode = new AdjustableExpressionsNode(node);
      defaultNode.setValue(value);
      return defaultNode;
   }

   public List<AdjustableExpressionNode> getValue() {
      return this.<List>get("value")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableExpressionNode::new))
         .orElse(new ArrayList<>());
   }

   public void setValue(List<AdjustableExpressionNode> value) {
      if (value == null) {
         throw new IllegalArgumentException("value cannot be null");
      }

      this.set("value", value);
   }

   public AdjustableExpressionsNode withValue(UnaryOperator<List<AdjustableExpressionNode>> value) {
      this.setValue(value.apply(this.getValue()));
      return this;
   }
}
