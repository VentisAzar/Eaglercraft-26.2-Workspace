package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.SliceListAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyConstantNode extends AdjustableInjectorNode implements SliceListAnnotationNode {
   public AdjustableModifyConstantNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyConstantNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_CONSTANT.desc());
      return new AdjustableModifyConstantNode(node);
   }

   public AdjustableModifyConstantNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableModifyConstantNode)SliceListAnnotationNode.super.withSlice(slice);
   }

   public List<AdjustableConstantNode> getConstant() {
      return this.<List>get("constant")
         .map(nodes -> AdjustableAnnotationNode.fromList((List<AnnotationNode>)nodes, AdjustableConstantNode::new))
         .orElse(new ArrayList<>());
   }

   public void setConstant(List<AdjustableConstantNode> constant) {
      this.set("constant", constant);
   }

   public AdjustableModifyConstantNode withConstant(UnaryOperator<List<AdjustableConstantNode>> constant) {
      this.setConstant(constant.apply(this.getConstant()));
      return this;
   }

   public AdjustableModifyConstantNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyConstantNode)super.withMethod(method);
   }

   public AdjustableModifyConstantNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableModifyConstantNode)super.withTarget(target);
   }

   public AdjustableModifyConstantNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyConstantNode)super.withRemap(remap);
   }

   public AdjustableModifyConstantNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyConstantNode)super.withRequire(require);
   }

   public AdjustableModifyConstantNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyConstantNode)super.withExpect(expect);
   }

   public AdjustableModifyConstantNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyConstantNode)super.withAllow(allow);
   }

   public AdjustableModifyConstantNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableModifyConstantNode)super.withConstraints(constraints);
   }

   public AdjustableModifyConstantNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableModifyConstantNode)super.withOrder(order);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      super.applyRefmap(refmapApplicator);
      SliceListAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
