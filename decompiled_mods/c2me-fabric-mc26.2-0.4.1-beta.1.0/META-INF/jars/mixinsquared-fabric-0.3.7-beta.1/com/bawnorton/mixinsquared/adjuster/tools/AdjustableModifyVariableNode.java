package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.AtAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.NthTargetAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.PrintableAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.SliceAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableModifyVariableNode
   extends AdjustableInjectorNode
   implements SliceAnnotationNode,
   AtAnnotationNode,
   NthTargetAnnotationNode,
   PrintableAnnotationNode {
   public AdjustableModifyVariableNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableModifyVariableNode defaultNode(AdjustableAtNode atNode) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.MODIFY_VARIABLE.desc());
      AdjustableModifyVariableNode defaultNode = new AdjustableModifyVariableNode(node);
      defaultNode.setAt(atNode);
      return defaultNode;
   }

   public AdjustableModifyVariableNode withSlice(UnaryOperator<AdjustableSliceNode> slice) {
      return (AdjustableModifyVariableNode)SliceAnnotationNode.super.withSlice(slice);
   }

   public AdjustableModifyVariableNode withAt(UnaryOperator<AdjustableAtNode> at) {
      return (AdjustableModifyVariableNode)AtAnnotationNode.super.withAt(at);
   }

   public AdjustableModifyVariableNode withPrint(UnaryOperator<Boolean> print) {
      return (AdjustableModifyVariableNode)PrintableAnnotationNode.super.withPrint(print);
   }

   public AdjustableModifyVariableNode withOrdinal(UnaryOperator<Integer> ordinal) {
      return (AdjustableModifyVariableNode)NthTargetAnnotationNode.super.withOrdinal(ordinal);
   }

   public AdjustableModifyVariableNode withIndex(UnaryOperator<Integer> index) {
      return (AdjustableModifyVariableNode)NthTargetAnnotationNode.super.withIndex(index);
   }

   public List<String> getName() {
      return this.<ArrayList<String>>get("name").orElse(new ArrayList<>());
   }

   public void setName(List<String> name) {
      this.set("name", name);
   }

   public AdjustableModifyVariableNode withName(UnaryOperator<List<String>> name) {
      this.setName(name.apply(this.getName()));
      return this;
   }

   public boolean getArgsOnly() {
      return this.<Boolean>get("argsOnly").orElse(false);
   }

   public void setArgsOnly(boolean argsOnly) {
      this.set("argsOnly", argsOnly);
   }

   public AdjustableModifyVariableNode withArgsOnly(UnaryOperator<Boolean> argsOnly) {
      this.setArgsOnly(argsOnly.apply(this.getArgsOnly()));
      return this;
   }

   public AdjustableModifyVariableNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableModifyVariableNode)super.withMethod(method);
   }

   public AdjustableModifyVariableNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableModifyVariableNode)super.withTarget(target);
   }

   public AdjustableModifyVariableNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableModifyVariableNode)super.withRemap(remap);
   }

   public AdjustableModifyVariableNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableModifyVariableNode)super.withRequire(require);
   }

   public AdjustableModifyVariableNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableModifyVariableNode)super.withExpect(expect);
   }

   public AdjustableModifyVariableNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableModifyVariableNode)super.withAllow(allow);
   }

   public AdjustableModifyVariableNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableModifyVariableNode)super.withConstraints(constraints);
   }

   public AdjustableModifyVariableNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableModifyVariableNode)super.withOrder(order);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      super.applyRefmap(refmapApplicator);
      SliceAnnotationNode.super.applyRefmap(refmapApplicator);
      AtAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
