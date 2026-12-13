package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.OptionalIdAnnotationNode;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableSliceNode extends AdjustableAnnotationNode implements OptionalIdAnnotationNode {
   public AdjustableSliceNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableSliceNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.SLICE.desc());
      return new AdjustableSliceNode(node);
   }

   public AdjustableSliceNode withId(UnaryOperator<String> id) {
      return (AdjustableSliceNode)OptionalIdAnnotationNode.super.withId(id);
   }

   public AdjustableAtNode getFrom() {
      return this.<AnnotationNode>get("from").map(AdjustableAtNode::new).orElse(AdjustableAtNode.InjectionPoint.HEAD.toNode());
   }

   public void setFrom(AdjustableAtNode from) {
      this.set("from", from);
   }

   public AdjustableSliceNode withFrom(UnaryOperator<AdjustableAtNode> from) {
      this.setFrom(from.apply(this.getFrom()));
      return this;
   }

   public AdjustableAtNode getTo() {
      return this.<AnnotationNode>get("to").map(AdjustableAtNode::new).orElse(AdjustableAtNode.InjectionPoint.TAIL.toNode());
   }

   public void setTo(AdjustableAtNode to) {
      this.set("to", to);
   }

   public AdjustableSliceNode withTo(UnaryOperator<AdjustableAtNode> to) {
      this.setTo(to.apply(this.getTo()));
      return this;
   }
}
