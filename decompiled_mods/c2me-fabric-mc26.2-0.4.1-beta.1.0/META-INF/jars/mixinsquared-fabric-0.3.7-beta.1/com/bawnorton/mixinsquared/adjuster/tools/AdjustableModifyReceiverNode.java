package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyReceiverNode extends AdjustableMixinExtrasInjectorNode {
   public AdjustableModifyReceiverNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyReceiverNode defaultNode(List<String> methods, List<AdjustableAtNode> atNodes) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_RECIEVER.desc());
      AdjustableModifyReceiverNode defaultNode = new AdjustableModifyReceiverNode(node);
      defaultNode.setMethod(methods);
      defaultNode.setAt(atNodes);
      return defaultNode;
   }

   public AdjustableModifyReceiverNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyReceiverNode)super.withMethod(method);
   }

   public AdjustableModifyReceiverNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableModifyReceiverNode)super.withAt(at);
   }

   public AdjustableModifyReceiverNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableModifyReceiverNode)super.withSlice(slice);
   }

   public AdjustableModifyReceiverNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyReceiverNode)super.withRemap(remap);
   }

   public AdjustableModifyReceiverNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyReceiverNode)super.withRequire(require);
   }

   public AdjustableModifyReceiverNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyReceiverNode)super.withExpect(expect);
   }

   public AdjustableModifyReceiverNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyReceiverNode)super.withAllow(allow);
   }
}
