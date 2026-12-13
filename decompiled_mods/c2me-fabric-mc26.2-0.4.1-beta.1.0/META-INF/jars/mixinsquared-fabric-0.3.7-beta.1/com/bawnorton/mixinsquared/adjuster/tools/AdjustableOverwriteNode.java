package com.bawnorton.mixinsquared.adjuster.tools;

import com.bawnorton.mixinsquared.adjuster.tools.type.ConstraintAnnotationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.objectweb.asm.tree.AnnotationNode;

public class AdjustableOverwriteNode extends RemapperHolderAnnotationNode implements ConstraintAnnotationNode {
   public AdjustableOverwriteNode(AnnotationNode node) {
      super(node);
   }

   public static AdjustableOverwriteNode defaultNode() {
      AnnotationNode node = new AnnotationNode(AdjustableAnnotationNode.KnownAnnotations.OVERWRITE.desc());
      return new AdjustableOverwriteNode(node);
   }

   public AdjustableOverwriteNode withConstraints(UnaryOperator<String> constraints) {
      return (AdjustableOverwriteNode)ConstraintAnnotationNode.super.withConstraints(constraints);
   }

   public List<String> getAliases() {
      return this.<ArrayList<String>>get("aliases").orElse(new ArrayList<>());
   }

   public void setAliases(List<String> aliases) {
      this.set("aliases", aliases);
   }

   public AdjustableOverwriteNode withAliases(UnaryOperator<List<String>> aliases) {
      this.setAliases(aliases.apply(this.getAliases()));
      return this;
   }

   @Internal
   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
   }
}
