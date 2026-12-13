package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyExpressionValueNode extends AdjustableMixinExtrasInjectorNode {
   public AdjustableModifyExpressionValueNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyExpressionValueNode defaultNode(List<String> methods, List<AdjustableAtNode> atNodes) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_EXPRESSION_VALUE.desc());
      AdjustableModifyExpressionValueNode defaultNode = new AdjustableModifyExpressionValueNode(node);
      defaultNode.setMethod(methods);
      defaultNode.setAt(atNodes);
      return defaultNode;
   }

   public AdjustableModifyExpressionValueNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyExpressionValueNode)super.withMethod(method);
   }

   public AdjustableModifyExpressionValueNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableModifyExpressionValueNode)super.withAt(at);
   }

   public AdjustableModifyExpressionValueNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableModifyExpressionValueNode)super.withSlice(slice);
   }

   public AdjustableModifyExpressionValueNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyExpressionValueNode)super.withRemap(remap);
   }

   public AdjustableModifyExpressionValueNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyExpressionValueNode)super.withRequire(require);
   }

   public AdjustableModifyExpressionValueNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyExpressionValueNode)super.withExpect(expect);
   }

   public AdjustableModifyExpressionValueNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyExpressionValueNode)super.withAllow(allow);
   }
}
