package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.AtAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.SliceAnnotationNode;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyArgsNode extends AdjustableInjectorNode implements SliceAnnotationNode, AtAnnotationNode {
   public AdjustableModifyArgsNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyArgsNode defaultNode(AdjustableAtNode atNode) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_ARGS.desc());
      AdjustableModifyArgsNode defaultNode = new AdjustableModifyArgsNode(node);
      defaultNode.setAt(atNode);
      return defaultNode;
   }

   public AdjustableModifyArgsNode withSlice(UnaryOperator<AdjustableSliceNode> slice) {
      return (AdjustableModifyArgsNode)SliceAnnotationNode.super.withSlice(slice);
   }

   public AdjustableModifyArgsNode withAt(UnaryOperator<AdjustableAtNode> at) {
      return (AdjustableModifyArgsNode)AtAnnotationNode.super.withAt(at);
   }

   public AdjustableModifyArgsNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyArgsNode)super.withMethod(method);
   }

   public AdjustableModifyArgsNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableModifyArgsNode)super.withTarget(target);
   }

   public AdjustableModifyArgsNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyArgsNode)super.withRemap(remap);
   }

   public AdjustableModifyArgsNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyArgsNode)super.withRequire(require);
   }

   public AdjustableModifyArgsNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyArgsNode)super.withExpect(expect);
   }

   public AdjustableModifyArgsNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyArgsNode)super.withAllow(allow);
   }

   public AdjustableModifyArgsNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableModifyArgsNode)super.withConstraints(constraints);
   }

   public AdjustableModifyArgsNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableModifyArgsNode)super.withOrder(order);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      super.applyRefmap(refmapApplicator);
      SliceAnnotationNode.super.applyRefmap(refmapApplicator);
      AtAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
