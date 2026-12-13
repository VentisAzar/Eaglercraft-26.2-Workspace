package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.OptionalIdAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableExpressionNode extends AdjustableAnnotationNode implements OptionalIdAnnotationNode {
   public AdjustableExpressionNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableExpressionNode defaultNode(List<String> value) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.EXPRESSION.desc());
      AdjustableExpressionNode defaultNode = new AdjustableExpressionNode(node);
      defaultNode.setValue(value);
      return defaultNode;
   }

   public AdjustableExpressionNode withId(UnaryOperator<String> id) {
      return (AdjustableExpressionNode)OptionalIdAnnotationNode.super.withId(id);
   }

   public List<String> getValue() {
      return this.<ArrayList<String>>get("value").orElse(new ArrayList<>());
   }

   public void setValue(List<String> value) {
      if (value == null) {
         throw new IllegalArgumentException("value cannot be null");
      }

      this.set("value", value);
   }

   public AdjustableExpressionNode withValue(UnaryOperator<List<String>> value) {
      this.setValue(value.apply(this.getValue()));
      return this;
   }
}
