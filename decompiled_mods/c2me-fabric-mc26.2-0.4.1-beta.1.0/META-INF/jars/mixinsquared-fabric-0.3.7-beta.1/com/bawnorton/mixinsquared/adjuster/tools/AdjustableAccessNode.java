package com.bawnorton.mixinsquared.adjuster.tools;

import java.util.function.UnaryOperator;
import org.objectweb.asm.tree.AnnotationNode;

public abstract class AdjustableAccessNode extends RemapperHolderAnnotationNode {
   protected AdjustableAccessNode(AnnotationNode node) {
      super(node);
   }

   public String getValue() {
      return this.<String>get("value").orElse("");
   }

   public void setValue(String value) {
      if (value == null) {
         throw new IllegalArgumentException("Value cannot be null");
      }

      this.set("value", value);
   }

   public AdjustableAccessNode withValue(UnaryOperator<String> value) {
      this.setValue(value.apply(this.getValue()));
      return this;
   }

   @Override
   public void applyRefmap(UnaryOperator<String> refmapApplicator) {
      this.withValue(refmapApplicator);
   }
}
