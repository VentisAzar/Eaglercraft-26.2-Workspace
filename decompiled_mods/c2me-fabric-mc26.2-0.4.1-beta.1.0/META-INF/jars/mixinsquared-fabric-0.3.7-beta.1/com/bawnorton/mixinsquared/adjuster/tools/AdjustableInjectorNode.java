package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.ConstraintAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.MatchCountAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.MethodListAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.OrderAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public abstract class AdjustableInjectorNode
   extends RemapperHolderAnnotationNode
   implements MethodListAnnotationNode,
   MatchCountAnnotationNode,
   ConstraintAnnotationNode,
   OrderAnnotationNode {
   protected AdjustableInjectorNode(AnnotationNode node) {
      super(node);
   }

   public AdjustableInjectorNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableInjectorNode)MethodListAnnotationNode.super.withMethod(method);
   }

   public List<AdjustableDescNode> getTarget() {
      return this.<List>get("target")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableDescNode::new))
         .orElse(new ArrayList<>());
   }

   public void setTarget(List<AdjustableDescNode> target) {
      this.set("target", target);
   }

   public AdjustableInjectorNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      this.setTarget(target.apply(this.getTarget()));
      return this;
   }

   public AdjustableInjectorNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableInjectorNode)MatchCountAnnotationNode.super.withRequire(require);
   }

   public AdjustableInjectorNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableInjectorNode)MatchCountAnnotationNode.super.withExpect(expect);
   }

   public AdjustableInjectorNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableInjectorNode)MatchCountAnnotationNode.super.withAllow(allow);
   }

   public AdjustableInjectorNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableInjectorNode)ConstraintAnnotationNode.super.withConstraints(constraints);
   }

   public AdjustableInjectorNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableInjectorNode)OrderAnnotationNode.super.withOrder(order);
   }
}
