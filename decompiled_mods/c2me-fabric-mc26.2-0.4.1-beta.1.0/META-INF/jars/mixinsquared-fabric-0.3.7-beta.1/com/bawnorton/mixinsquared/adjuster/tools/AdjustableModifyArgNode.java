package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.IndexedAnnotationNode;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyArgNode extends AdjustableModifyArgsNode implements IndexedAnnotationNode {
   public AdjustableModifyArgNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyArgNode defaultNode(AdjustableAtNode atNode) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_ARG.desc());
      AdjustableModifyArgNode defaultNode = new AdjustableModifyArgNode(node);
      defaultNode.setAt(atNode);
      return defaultNode;
   }

   public AdjustableModifyArgNode withIndex(UnaryOperator<Integer> index) {
      return (AdjustableModifyArgNode)IndexedAnnotationNode.super.withIndex(index);
   }

   public AdjustableModifyArgNode withSlice(UnaryOperator<AdjustableSliceNode> slice) {
      return (AdjustableModifyArgNode)super.withSlice(slice);
   }

   public AdjustableModifyArgNode withAt(UnaryOperator<AdjustableAtNode> at) {
      return (AdjustableModifyArgNode)super.withAt(at);
   }

   public AdjustableModifyArgNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyArgNode)super.withMethod(method);
   }

   public AdjustableModifyArgNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableModifyArgNode)super.withTarget(target);
   }

   public AdjustableModifyArgNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyArgNode)super.withRemap(remap);
   }

   public AdjustableModifyArgNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyArgNode)super.withRequire(require);
   }

   public AdjustableModifyArgNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyArgNode)super.withExpect(expect);
   }

   public AdjustableModifyArgNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyArgNode)super.withAllow(allow);
   }

   public AdjustableModifyArgNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableModifyArgNode)super.withConstraints(constraints);
   }

   public AdjustableModifyArgNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableModifyArgNode)super.withOrder(order);
   }
}
