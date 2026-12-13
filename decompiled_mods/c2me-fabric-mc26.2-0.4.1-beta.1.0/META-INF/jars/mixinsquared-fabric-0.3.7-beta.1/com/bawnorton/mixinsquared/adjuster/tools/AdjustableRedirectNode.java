package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.AtAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.SliceAnnotationNode;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableRedirectNode extends AdjustableInjectorNode implements SliceAnnotationNode, AtAnnotationNode {
   public AdjustableRedirectNode(AnnotationNode node) {
      super(node);
   }

   public AdjustableRedirectNode defaultNode(AdjustableAtNode atNode) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.REDIRECT.desc());
      AdjustableRedirectNode defaultNode = new AdjustableRedirectNode(node);
      defaultNode.setAt(atNode);
      return defaultNode;
   }

   public AdjustableRedirectNode withSlice(UnaryOperator<AdjustableSliceNode> slice) {
      return (AdjustableRedirectNode)SliceAnnotationNode.super.withSlice(slice);
   }

   public AdjustableRedirectNode withAt(UnaryOperator<AdjustableAtNode> at) {
      return (AdjustableRedirectNode)AtAnnotationNode.super.withAt(at);
   }

   public AdjustableRedirectNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableRedirectNode)super.withMethod(method);
   }

   public AdjustableRedirectNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableRedirectNode)super.withTarget(target);
   }

   public AdjustableRedirectNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableRedirectNode)super.withRemap(remap);
   }

   public AdjustableRedirectNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableRedirectNode)super.withRequire(require);
   }

   public AdjustableRedirectNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableRedirectNode)super.withExpect(expect);
   }

   public AdjustableRedirectNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableRedirectNode)super.withAllow(allow);
   }

   public AdjustableRedirectNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableRedirectNode)super.withConstraints(constraints);
   }

   public AdjustableRedirectNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableRedirectNode)super.withOrder(order);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      super.applyRefmap(refmapApplicator);
      SliceAnnotationNode.super.applyRefmap(refmapApplicator);
      AtAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
