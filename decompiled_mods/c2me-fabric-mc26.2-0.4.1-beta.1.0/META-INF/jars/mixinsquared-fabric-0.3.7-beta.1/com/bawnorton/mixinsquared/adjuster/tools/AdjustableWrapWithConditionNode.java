package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableWrapWithConditionNode extends AdjustableMixinExtrasInjectorNode {
   public AdjustableWrapWithConditionNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableWrapWithConditionNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.WRAP_WITH_CONDITION.desc());
      return new AdjustableWrapWithConditionNode(node);
   }

   public AdjustableWrapWithConditionNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableWrapWithConditionNode)super.withMethod(method);
   }

   public AdjustableWrapWithConditionNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableWrapWithConditionNode)super.withAt(at);
   }

   public AdjustableWrapWithConditionNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableWrapWithConditionNode)super.withSlice(slice);
   }

   public AdjustableWrapWithConditionNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableWrapWithConditionNode)super.withRemap(remap);
   }

   public AdjustableWrapWithConditionNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableWrapWithConditionNode)super.withRequire(require);
   }

   public AdjustableWrapWithConditionNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableWrapWithConditionNode)super.withExpect(expect);
   }

   public AdjustableWrapWithConditionNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableWrapWithConditionNode)super.withAllow(allow);
   }
}
