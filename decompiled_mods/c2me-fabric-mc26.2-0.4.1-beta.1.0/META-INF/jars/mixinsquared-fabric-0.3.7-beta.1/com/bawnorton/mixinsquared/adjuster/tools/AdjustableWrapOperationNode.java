package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableWrapOperationNode extends AdjustableMixinExtrasInjectorNode {
   public AdjustableWrapOperationNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableWrapOperationNode defaultNode(List<String> methods) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.WRAP_OPERATION.desc());
      AdjustableWrapOperationNode defaultNode = new AdjustableWrapOperationNode(node);
      defaultNode.setMethod(methods);
      return defaultNode;
   }

   @Override
   public List<AdjustableAtNode> getAt() {
      List<AdjustableAtNode> at = super.getAt();
      return at == null ? new ArrayList<>() : at;
   }

   public List<AdjustableConstantNode> getConstant() {
      return this.<List>get("constants")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableConstantNode::new))
         .orElse(new ArrayList<>());
   }

   public void setConstant(List<AdjustableConstantNode> constants) {
      this.set("constant", constants);
   }

   public AdjustableWrapOperationNode withConstant(UnaryOperator<List<AdjustableConstantNode>> constants) {
      this.setConstant(constants.apply(this.getConstant()));
      return this;
   }

   public AdjustableWrapOperationNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableWrapOperationNode)super.withMethod(method);
   }

   public AdjustableWrapOperationNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableWrapOperationNode)super.withAt(at);
   }

   public AdjustableWrapOperationNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableWrapOperationNode)super.withSlice(slice);
   }

   public AdjustableWrapOperationNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableWrapOperationNode)super.withRemap(remap);
   }

   public AdjustableWrapOperationNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableWrapOperationNode)super.withRequire(require);
   }

   public AdjustableWrapOperationNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableWrapOperationNode)super.withExpect(expect);
   }

   public AdjustableWrapOperationNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableWrapOperationNode)super.withAllow(allow);
   }
}
