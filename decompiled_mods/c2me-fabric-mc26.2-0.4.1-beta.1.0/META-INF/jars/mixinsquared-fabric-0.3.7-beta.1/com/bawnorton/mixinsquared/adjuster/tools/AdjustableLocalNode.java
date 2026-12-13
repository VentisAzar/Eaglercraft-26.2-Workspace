package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.NthTargetAnnotationNode;
import com.bawnorton.mixinsquared.adjuster.tools.type.PrintableAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableLocalNode extends AdjustableAnnotationNode implements PrintableAnnotationNode, NthTargetAnnotationNode {
   public AdjustableLocalNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableLocalNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.LOCAL.desc());
      return new AdjustableLocalNode(node);
   }

   public AdjustableLocalNode withPrint(UnaryOperator<Boolean> print) {
      return (AdjustableLocalNode)PrintableAnnotationNode.super.withPrint(print);
   }

   public AdjustableLocalNode withOrdinal(UnaryOperator<Integer> ordinal) {
      return (AdjustableLocalNode)NthTargetAnnotationNode.super.withOrdinal(ordinal);
   }

   public AdjustableLocalNode withIndex(UnaryOperator<Integer> index) {
      return (AdjustableLocalNode)NthTargetAnnotationNode.super.withIndex(index);
   }

   public List<String> getName() {
      return this.<ArrayList<String>>get("name").orElse(new ArrayList<>());
   }

   public void setName(List<String> name) {
      this.set("name", name);
   }

   public AdjustableLocalNode withName(UnaryOperator<List<String>> name) {
      this.setName(name.apply(this.getName()));
      return this;
   }

   public boolean getArgsOnly() {
      return this.<Boolean>get("argsOnly").orElse(false);
   }

   public void setArgsOnly(boolean argsOnly) {
      this.set("argsOnly", argsOnly);
   }

   public AdjustableLocalNode withArgsOnly(UnaryOperator<Boolean> argsOnly) {
      this.setArgsOnly(argsOnly.apply(this.getArgsOnly()));
      return this;
   }

   public Class<?> getType() {
      return this.<Class<?>>get("type").orElse(void.class);
   }

   public void setType(Class<?> type) {
      this.set("type", type);
   }

   public AdjustableLocalNode withType(UnaryOperator<Class<?>> type) {
      this.setType(type.apply(this.getType()));
      return this;
   }
}
