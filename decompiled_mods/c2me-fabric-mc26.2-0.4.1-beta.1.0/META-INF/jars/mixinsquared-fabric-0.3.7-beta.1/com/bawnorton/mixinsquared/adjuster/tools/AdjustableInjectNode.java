package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.AtListAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.OptionalIdAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.SliceListAnnotationNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

public class AdjustableInjectNode extends AdjustableInjectorNode implements SliceListAnnotationNode, AtListAnnotationNode, OptionalIdAnnotationNode {
   public AdjustableInjectNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableInjectNode defaultNode(AdjustableAtNode... atNodes) {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.INJECT.desc());
      AdjustableInjectNode defaultNode = new AdjustableInjectNode(node);
      defaultNode.setAt(new ArrayList<>(Arrays.asList(atNodes)));
      return defaultNode;
   }

   public AdjustableInjectNode withId(UnaryOperator<String> id) {
      return (AdjustableInjectNode)OptionalIdAnnotationNode.super.withId(id);
   }

   public AdjustableInjectNode withSlice(UnaryOperator<List<AdjustableSliceNode>> slice) {
      return (AdjustableInjectNode)SliceListAnnotationNode.super.withSlice(slice);
   }

   public AdjustableInjectNode withAt(UnaryOperator<List<AdjustableAtNode>> at) {
      return (AdjustableInjectNode)AtListAnnotationNode.super.withAt(at);
   }

   public boolean getCancellable() {
      return this.<Boolean>get("cancellable").orElse(false);
   }

   public void setCancellable(boolean cancellable) {
      this.set("cancellable", cancellable);
   }

   public AdjustableInjectNode withCancellable(UnaryOperator<Boolean> cancellable) {
      this.setCancellable(cancellable.apply(this.getCancellable()));
      return this;
   }

   public LocalCapture getLocals() {
      return this.getEnum("locals", LocalCapture.class).orElse(LocalCapture.NO_CAPTURE);
   }

   public void setLocals(LocalCapture locals) {
      this.set("locals", locals);
   }

   public AdjustableInjectNode withLocals(UnaryOperator<LocalCapture> locals) {
      this.setLocals(locals.apply(this.getLocals()));
      return this;
   }

   public AdjustableInjectNode withMethod(UnaryOperator<List<String>> method) {
      return (AdjustableInjectNode)super.withMethod(method);
   }

   public AdjustableInjectNode withTarget(UnaryOperator<List<AdjustableDescNode>> target) {
      return (AdjustableInjectNode)super.withTarget(target);
   }

   public AdjustableInjectNode withRemap(UnaryOperator<Boolean> remap) {
      return (AdjustableInjectNode)super.withRemap(remap);
   }

   public AdjustableInjectNode withRequire(UnaryOperator<Integer> require) {
      return (AdjustableInjectNode)super.withRequire(require);
   }

   public AdjustableInjectNode withExpect(UnaryOperator<Integer> expect) {
      return (AdjustableInjectNode)super.withExpect(expect);
   }

   public AdjustableInjectNode withAllow(UnaryOperator<Integer> allow) {
      return (AdjustableInjectNode)super.withAllow(allow);
   }

   public AdjustableInjectNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableInjectNode)super.withConstraints(constraints);
   }

   public AdjustableInjectNode withOrder(UnaryOperator<Integer> order) {
      return (AdjustableInjectNode)super.withOrder(order);
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      super.applyRefmap(refmapApplicator);
      SliceListAnnotationNode.super.applyRefmap(refmapApplicator);
      AtListAnnotationNode.super.applyRefmap(refmapApplicator);
   }
}
