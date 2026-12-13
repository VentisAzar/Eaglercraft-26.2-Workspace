package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyReturnValueNode extends AdjustableMixinExtrasInjectorNode {
   public AdjustableModifyReturnValueNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyReturnValueNode defaultNode(List<String> methods, List<AdjustableAtNode> atNodes) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_RETURN_VALUE.desc());
      AdjustableModifyReturnValueNode defaultNode = new AdjustableModifyReturnValueNode(node);
      defaultNode.setMethod(methods);
      defaultNode.setAt(atNodes);
      return defaultNode;
   }

   public AdjustableModifyReturnValueNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyReturnValueNode)super.withMethod(method);
   }

   public AdjustableModifyReturnValueNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableModifyReturnValueNode)super.withAt(at);
   }

   public AdjustableModifyReturnValueNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableModifyReturnValueNode)super.withSlice(slice);
   }

   public AdjustableModifyReturnValueNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyReturnValueNode)super.withRemap(remap);
   }

   public AdjustableModifyReturnValueNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyReturnValueNode)super.withRequire(require);
   }

   public AdjustableModifyReturnValueNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyReturnValueNode)super.withExpect(expect);
   }

   public AdjustableModifyReturnValueNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyReturnValueNode)super.withAllow(allow);
   }
}
