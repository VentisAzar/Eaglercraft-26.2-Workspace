package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.AtListAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.MatchCountAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.MethodListAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.SliceListAnnotationNode;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public abstract class AdjustableMixinExtrasInjectorNode
   extends RemapperHolderAnnotationNode
   implements MethodListAnnotationNode,
   SliceListAnnotationNode,
   AtListAnnotationNode,
   MatchCountAnnotationNode {
   protected AdjustableMixinExtrasInjectorNode(AnnotationNode node) {
      super(node);
   }

   public AdjustableMixinExtrasInjectorNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableMixinExtrasInjectorNode)MethodListAnnotationNode.super.withMethod(method);
   }

   public AdjustableMixinExtrasInjectorNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableMixinExtrasInjectorNode)AtListAnnotationNode.super.withAt(at);
   }

   public AdjustableMixinExtrasInjectorNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableMixinExtrasInjectorNode)SliceListAnnotationNode.super.withSlice(slice);
   }

   public AdjustableMixinExtrasInjectorNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableMixinExtrasInjectorNode)MatchCountAnnotationNode.super.withRequire(require);
   }

   public AdjustableMixinExtrasInjectorNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableMixinExtrasInjectorNode)MatchCountAnnotationNode.super.withExpect(expect);
   }

   public AdjustableMixinExtrasInjectorNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableMixinExtrasInjectorNode)MatchCountAnnotationNode.super.withAllow(allow);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      MethodListAnnotationNode.super.applyRefmap(refmapApplicator);
      SliceListAnnotationNode.super.applyRefmap(refmapApplicator);
      AtListAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
